// Copyright (c) [2023~2025] [ClkLog/上海至存网络科技有限公司]. All rights reserved.
// 
// This program is made available under the terms of the [ClkLog] License
// which accompanies this distribution, can be obtained from the root directory of this project.
//  
// 产品名称：ClkLog
// 产品型号：CDP企业版2.0
// 授权方：上海至存网络科技有限公司
// 受权方：福建省亿力信息技术有限公司
// 授权ID：CLKLOG-CDP2.0-C5675A2F
// 版本号：V2.2.2
// 发布时间：2025-12-30

package com.zcunsoft.clklog.api.services;

import com.zcunsoft.clklog.api.cfg.ClklogApiSetting;
import com.zcunsoft.clklog.api.entity.clickhouse.*;
import com.zcunsoft.clklog.api.models.enums.VisitorType;
import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import com.zcunsoft.clklog.api.models.user.GetUserDetailResponse;
import com.zcunsoft.clklog.api.models.uservisit.BaseUserVisit;
import com.zcunsoft.clklog.api.poi.DownloadBaseRequest;
import com.zcunsoft.clklog.api.poi.DownloadUserRequest;
import com.zcunsoft.clklog.api.services.utils.FilterBuildUtils;
import com.zcunsoft.clklog.api.utils.MathUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 下载用户相关的统计结果服务接口
 */
@Service
public class ExportUserServiceImpl implements IExportUserService {

    private final NamedParameterJdbcTemplate clickHouseJdbcTemplate;

    private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    private final ClklogApiSetting clklogApiSetting;

    /**
     * Instantiates a new Export report service.
     *
     * @param clickHouseJdbcTemplate the click house jdbc template
     * @param clklogApiSetting       the clklog api setting
     */
    public ExportUserServiceImpl(NamedParameterJdbcTemplate clickHouseJdbcTemplate,
                                 ClklogApiSetting clklogApiSetting) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.clklogApiSetting = clklogApiSetting;
    }

    private static final ThreadLocal<DecimalFormat> decimalFormat = ThreadLocal.withInitial(() -> new DecimalFormat("0.####"));

    @Override
    public GetUserDetailResponse getUserDetail(DownloadUserRequest downloadVisitorRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.is_first_day as is_first_day,sum(pv) as pv,sum(uv) as uv,sum(ip_count) as ip_count,sum(visit_time) as visit_time,sum(visit_count) as visit_count,sum(new_uv) as new_uv,sum(bounce_count) as bounce_count from flow_trend_bydate t";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(downloadVisitorRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(downloadVisitorRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(downloadVisitorRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(downloadVisitorRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(downloadVisitorRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(downloadVisitorRequest.getProvince(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " group by t.is_first_day ";
        List<FlowTrendbydate> visitorDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));
        GetUserDetailResponse response = new GetUserDetailResponse();
        FlowTrendbydate totalVisitorDetailbydate = null;
        Optional<FlowTrendbydate> optionalVisitorDetailbydate = visitorDetailbydateList.stream()
                .filter(f -> f.getIsFirstDay().equalsIgnoreCase("all")).findAny();
        if (optionalVisitorDetailbydate.isPresent()) {
            totalVisitorDetailbydate = optionalVisitorDetailbydate.get();
        }

        List<FlowDetail> visitorDetailList = new ArrayList<FlowDetail>();
        for (FlowTrendbydate visitorDetailbydate : visitorDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(visitorDetailbydate, totalVisitorDetailbydate);
            flowDetail.setVisitorType(VisitorType.getName(visitorDetailbydate.getIsFirstDay()));
            visitorDetailList.add(flowDetail);
        }
        response.setData(visitorDetailList);
        return response;
    }

    @Override
    public FlowDetail getUserTotal(List<String> channel, Timestamp startTime, Timestamp endTime, String projectName, List<String> country, List<String> province, String visitorType) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListVisitorDetailSql = "select sum(uv) as uv,sum(new_uv) as newUv from flow_trend_bydate t ";
        String getListVisitorLifeSql = "select sum(revisit_uv) as revisitUv,sum(silent_uv) as silentUv,sum(churn_uv) as churnUv from user_life_bydate t ";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(channel, paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(startTime, paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(endTime, paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(projectName, clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(country, paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(province, paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListVisitorLifeSql += " where  " + where.substring(4);
        }
        where = FilterBuildUtils.buildVisitorTypeFilter(visitorType, paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListVisitorDetailSql += " where " + where.substring(4);
        }

        FlowTrendbydate visitorDetailbydate = clickHouseJdbcTemplate.queryForObject(getListVisitorDetailSql, paramMap,
                new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));
        UserLifebydate visitorLifebydate = clickHouseJdbcTemplate.queryForObject(getListVisitorLifeSql, paramMap,
                new BeanPropertyRowMapper<UserLifebydate>(UserLifebydate.class));
        FlowDetail flowDetail = new FlowDetail();
        if (visitorDetailbydate != null) {
            flowDetail.setUv(visitorDetailbydate.getUv());
            flowDetail.setNewUv(visitorDetailbydate.getNewUv());
            if (visitorDetailbydate.getUv() > 0) {
                float newUvRate = visitorDetailbydate.getNewUv() * 1.0f / visitorDetailbydate.getUv();
                flowDetail.setNewUvRate(Float.parseFloat(decimalFormat.get().format(newUvRate * 100)));
            }
        }
        if (!VisitorType.New.getName().equalsIgnoreCase(visitorType)) {
            flowDetail.setChurn(visitorLifebydate.getChurnUv());
            flowDetail.setRevisit(visitorLifebydate.getRevisitUv());
            flowDetail.setSilent(visitorLifebydate.getSilentUv());
        }
        return flowDetail;
    }

    @Override
    public List<BaseUserVisit> getUserVisit(DownloadBaseRequest downloadBaseRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(v1_uv) as v1Uv,sum(v2_uv) as v2Uv,sum(v3_uv) as v3Uv,sum(v4_uv) as v4Uv,sum(v5_uv) as v5Uv,sum(v6_uv) as v6Uv,sum(v7_uv) as v7Uv,sum(v8_uv) as v8Uv,sum(v9_uv) as v9Uv,sum(v10_uv) as v10Uv,sum(v11_15_uv) as v11_15Uv,sum(v16_50_uv) as v16_50Uv,sum(v51_100_uv) as v51_100Uv,sum(v101_200_uv) as v101_200Uv,sum(v201_300_uv) as v201_300Uv,sum(v300_uv) as v300Uv from user_visit_stat_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(downloadBaseRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(downloadBaseRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(downloadBaseRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(downloadBaseRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(downloadBaseRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(downloadBaseRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(downloadBaseRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        List<UserVisitStatbydate> userVisitbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserVisitStatbydate>(UserVisitStatbydate.class));
        List<BaseUserVisit> baseUserVisitList = new ArrayList<BaseUserVisit>();
        BaseUserVisit baseUserVisit = null;
        Long total = 0L;
        if (userVisitbydateList.size() > 0) {
            UserVisitStatbydate userVisitbydate = userVisitbydateList.get(0);

            total = userVisitbydate.getV1Uv() + userVisitbydate.getV2Uv() + userVisitbydate.getV3Uv()
                    + userVisitbydate.getV4Uv() + userVisitbydate.getV5Uv() + userVisitbydate.getV6Uv()
                    + userVisitbydate.getV7Uv() + userVisitbydate.getV8Uv() + userVisitbydate.getV9Uv()
                    + userVisitbydate.getV10Uv() + userVisitbydate.getV11_15Uv() + userVisitbydate.getV16_50Uv()
                    + userVisitbydate.getV51_100Uv() + userVisitbydate.getV101_200Uv() + userVisitbydate.getV201_300Uv()
                    + userVisitbydate.getV300Uv();

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("1次");
            baseUserVisit.setValue(userVisitbydate.getV1Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV1Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("2次");
            baseUserVisit.setValue(userVisitbydate.getV2Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV2Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("3次");
            baseUserVisit.setValue(userVisitbydate.getV3Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV3Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("4次");
            baseUserVisit.setValue(userVisitbydate.getV4Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV4Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("5次");
            baseUserVisit.setValue(userVisitbydate.getV5Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV5Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("6次");
            baseUserVisit.setValue(userVisitbydate.getV6Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV6Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("7次");
            baseUserVisit.setValue(userVisitbydate.getV7Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV7Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("8次");
            baseUserVisit.setValue(userVisitbydate.getV8Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV8Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("9次");
            baseUserVisit.setValue(userVisitbydate.getV9Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV9Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("10次");
            baseUserVisit.setValue(userVisitbydate.getV10Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV10Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("11-15次");
            baseUserVisit.setValue(userVisitbydate.getV11_15Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV11_15Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("16-50次");
            baseUserVisit.setValue(userVisitbydate.getV16_50Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV16_50Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("51-100次");
            baseUserVisit.setValue(userVisitbydate.getV51_100Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV51_100Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("101-200次");
            baseUserVisit.setValue(userVisitbydate.getV101_200Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV101_200Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("201-300次");
            baseUserVisit.setValue(userVisitbydate.getV201_300Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV201_300Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("300次以上");
            baseUserVisit.setValue(userVisitbydate.getV300Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisitbydate.getV300Uv()));
            baseUserVisitList.add(baseUserVisit);
        }

        return baseUserVisitList;
    }

    @Override
    public List<BaseUserVisit> getUserPv(DownloadBaseRequest downloadBaseRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(pv1_uv) as pv1Uv,sum(pv2_5_uv) as pv2_5Uv,sum(pv6_10_uv) as pv6_10Uv,sum(pv11_20_uv) as pv11_20Uv,sum(pv21_30_uv) as pv21_30Uv,sum(pv31_40_uv) as pv31_40Uv,sum(pv41_50_uv) as pv41_50Uv,sum(pv51_100_uv) as pv51_100Uv,sum(pv101_uv) as pv101Uv from user_visituri_stat_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(downloadBaseRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(downloadBaseRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(downloadBaseRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(downloadBaseRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(downloadBaseRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(downloadBaseRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(downloadBaseRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        List<UserVisituriStatbydate> userPvbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserVisituriStatbydate>(UserVisituriStatbydate.class));
        List<BaseUserVisit> baseUserVisitList = new ArrayList<BaseUserVisit>();
        BaseUserVisit baseUserVisit = null;
        Long total = 0L;
        if (userPvbydateList.size() > 0) {
            UserVisituriStatbydate userPvbydate = userPvbydateList.get(0);

            total = userPvbydate.getPv1Uv() + userPvbydate.getPv2_5Uv() + userPvbydate.getPv6_10Uv()
                    + userPvbydate.getPv11_20Uv() + userPvbydate.getPv21_30Uv() + userPvbydate.getPv31_40Uv()
                    + userPvbydate.getPv41_50Uv() + userPvbydate.getPv51_100Uv() + userPvbydate.getPv101Uv();

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("1页");
            baseUserVisit.setValue(userPvbydate.getPv1Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userPvbydate.getPv1Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("2-5页");
            baseUserVisit.setValue(userPvbydate.getPv2_5Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userPvbydate.getPv2_5Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("6-10页");
            baseUserVisit.setValue(userPvbydate.getPv6_10Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userPvbydate.getPv6_10Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("11-20页");
            baseUserVisit.setValue(userPvbydate.getPv11_20Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userPvbydate.getPv11_20Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("21-30页");
            baseUserVisit.setValue(userPvbydate.getPv21_30Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userPvbydate.getPv21_30Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("31-40页");
            baseUserVisit.setValue(userPvbydate.getPv31_40Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userPvbydate.getPv31_40Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("41-50页");
            baseUserVisit.setValue(userPvbydate.getPv41_50Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userPvbydate.getPv41_50Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("51-100页");
            baseUserVisit.setValue(userPvbydate.getPv51_100Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userPvbydate.getPv51_100Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("100页以上");
            baseUserVisit.setValue(userPvbydate.getPv101Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userPvbydate.getPv101Uv()));
            baseUserVisitList.add(baseUserVisit);
        }
        return baseUserVisitList;
    }

    @Override
    public List<BaseUserVisit> getUserVisitTime(DownloadBaseRequest downloadBaseRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(vt0_10_uv) as vt0_10Uv,sum(vt10_30_uv) as vt10_30Uv,sum(vt30_60_uv) as vt30_60Uv,sum(vt60_120_uv) as vt60_120Uv,sum(vt120_180_uv) as vt120_180Uv,sum(vt180_240_uv) as vt180_240Uv,sum(vt240_300_uv) as vt240_300Uv,sum(vt300_600_uv) as vt300_600Uv,sum(vt600_1800_uv) as vt600_1800Uv,sum(vt1800_3600_uv) as vt1800_3600Uv,sum(vt3600_uv) as vt3600Uv from user_visit_stat_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(downloadBaseRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(downloadBaseRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(downloadBaseRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(downloadBaseRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(downloadBaseRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(downloadBaseRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(downloadBaseRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        List<UserVisitStatbydate> userVisitTimebydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserVisitStatbydate>(UserVisitStatbydate.class));
        List<BaseUserVisit> baseUserVisitList = new ArrayList<BaseUserVisit>();
        BaseUserVisit baseUserVisit = null;
        Long total = 0L;
        if (userVisitTimebydateList.size() > 0) {
            UserVisitStatbydate userVisittimebydate = userVisitTimebydateList.get(0);

            total = userVisittimebydate.getVt0_10Uv() + userVisittimebydate.getVt10_30Uv()
                    + userVisittimebydate.getVt30_60Uv() + userVisittimebydate.getVt60_120Uv()
                    + userVisittimebydate.getVt120_180Uv() + userVisittimebydate.getVt180_240Uv()
                    + userVisittimebydate.getVt240_300Uv() + userVisittimebydate.getVt300_600Uv()
                    + userVisittimebydate.getVt600_1800Uv() + userVisittimebydate.getVt1800_3600Uv()
                    + userVisittimebydate.getVt3600Uv();

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("0-10秒");
            baseUserVisit.setValue(userVisittimebydate.getVt0_10Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt0_10Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("10-30秒");
            baseUserVisit.setValue(userVisittimebydate.getVt10_30Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt10_30Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("30-60秒");
            baseUserVisit.setValue(userVisittimebydate.getVt30_60Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt30_60Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("1-2分钟");
            baseUserVisit.setValue(userVisittimebydate.getVt60_120Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt60_120Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("2-3分钟");
            baseUserVisit.setValue(userVisittimebydate.getVt120_180Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt120_180Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("3-4分钟");
            baseUserVisit.setValue(userVisittimebydate.getVt180_240Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt180_240Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("4-5分钟");
            baseUserVisit.setValue(userVisittimebydate.getVt240_300Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt240_300Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("5-10分钟");
            baseUserVisit.setValue(userVisittimebydate.getVt300_600Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt300_600Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("10-30分钟");
            baseUserVisit.setValue(userVisittimebydate.getVt600_1800Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt600_1800Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("30-60分钟");
            baseUserVisit.setValue(userVisittimebydate.getVt1800_3600Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt1800_3600Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("1小时以上");
            baseUserVisit.setValue(userVisittimebydate.getVt3600Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisittimebydate.getVt3600Uv()));
            baseUserVisitList.add(baseUserVisit);
        }
        return baseUserVisitList;
    }

    @Override
    public List<BaseUserVisit> getUserVisitUri(DownloadBaseRequest downloadBaseRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(v1_uri) as v1_uri,sum(v2_5_uri) as v2_5_uri,sum(v6_10_uri) as v6_10_uri,sum(v11_20_uri) as v11_20_uri,sum(v21_30_uri) as v21_30_uri,sum(v31_40_uri) as v31_40_uri,sum(v41_50_uri) as v41_50_uri,sum(v51_100_uri) as v51_100_uri,sum(v100_uri) as v100_uri from user_visituri_stat_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(downloadBaseRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(downloadBaseRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(downloadBaseRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(downloadBaseRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(downloadBaseRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(downloadBaseRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(downloadBaseRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        List<UserVisituriStatbydate> userVisitTimebydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserVisituriStatbydate>(UserVisituriStatbydate.class));

        List<BaseUserVisit> baseUserVisitList = new ArrayList<BaseUserVisit>();
        BaseUserVisit baseUserVisit = null;
        Long total = 0L;
        if (userVisitTimebydateList.size() > 0) {
            UserVisituriStatbydate userVisituribydate = userVisitTimebydateList.get(0);

            total = userVisituribydate.getV1Uri() + userVisituribydate.getV2_5Uri() + userVisituribydate.getV6_10Uri()
                    + userVisituribydate.getV11_20Uri() + userVisituribydate.getV21_30Uri()
                    + userVisituribydate.getV31_40Uri() + userVisituribydate.getV41_50Uri()
                    + userVisituribydate.getV51_100Uri() + userVisituribydate.getV100Uri();

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("1页");
            baseUserVisit.setValue(userVisituribydate.getV1Uri());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisituribydate.getV1Uri()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("2-5页");
            baseUserVisit.setValue(userVisituribydate.getV2_5Uri());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisituribydate.getV2_5Uri()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("6-10页");
            baseUserVisit.setValue(userVisituribydate.getV6_10Uri());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisituribydate.getV6_10Uri()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("11-20页");
            baseUserVisit.setValue(userVisituribydate.getV11_20Uri());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisituribydate.getV11_20Uri()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("21-30页");
            baseUserVisit.setValue(userVisituribydate.getV21_30Uri());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisituribydate.getV21_30Uri()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("31-40页");
            baseUserVisit.setValue(userVisituribydate.getV31_40Uri());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisituribydate.getV31_40Uri()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("41-50页");
            baseUserVisit.setValue(userVisituribydate.getV41_50Uri());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisituribydate.getV41_50Uri()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("51-100页");
            baseUserVisit.setValue(userVisituribydate.getV51_100Uri());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisituribydate.getV51_100Uri()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("100页以上");
            baseUserVisit.setValue(userVisituribydate.getV100Uri());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userVisituribydate.getV100Uri()));
            baseUserVisitList.add(baseUserVisit);

        }
        return baseUserVisitList;
    }

    @Override
    public List<BaseUserVisit> getUserLatestTime(DownloadBaseRequest downloadBaseRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select countDistinct(if(p1.days_diff = 0, p1.user_id, NULL)) AS lt0_uv,countDistinct(if(p1.days_diff = 1, p1.user_id, NULL)) AS lt1_uv,countDistinct(if(p1.days_diff = 2, p1.user_id, NULL)) AS lt2_uv,"
                + "countDistinct(if(p1.days_diff > 2 AND p1.days_diff <=7, p1.user_id, NULL)) AS lt3_7_uv,countDistinct(if(p1.days_diff > 7 AND p1.days_diff <=15, p1.user_id, NULL)) AS lt8_15_uv,"
                + "countDistinct(if(p1.days_diff > 15 AND p1.days_diff <=30, p1.user_id, NULL)) AS lt16_30_uv,countDistinct(if(p1.days_diff > 30 AND p1.days_diff <=90, p1.user_id, NULL)) AS lt31_90_uv,"
                + "countDistinct(if(p1.days_diff > 90 AND p1.days_diff <=180, p1.user_id, NULL)) AS lt91_180_uv,countDistinct(if(p1.days_diff > 180 AND p1.days_diff <=365, p1.user_id, NULL)) AS lt181_365_uv,"
                + "countDistinct(if(p1.days_diff > 365, p1.user_id, NULL)) AS lt365_uv from "
                + "(select user_id as user_id,dateDiff('day',toDate(max(stat_date)),now()) as days_diff from user_base_bydate t ";
        String where = "";
        where = FilterBuildUtils.buildChannelByAllFilter(downloadBaseRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(downloadBaseRequest.getProjectName(), clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeByAllFilter(downloadBaseRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryByAllFilter(downloadBaseRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByAllFilter(downloadBaseRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " group by user_id) p1 ";
        List<UserLatesttimebydate> userLatesttimebydateList = clickHouseJdbcTemplate.query(getListSql, paramMap, new BeanPropertyRowMapper<UserLatesttimebydate>(UserLatesttimebydate.class));
        List<BaseUserVisit> baseUserVisitList = new ArrayList<BaseUserVisit>();
        BaseUserVisit baseUserVisit = null;
        Long total = 0L;
        if (userLatesttimebydateList.size() > 0) {
            UserLatesttimebydate userLatesttimebydate = userLatesttimebydateList.get(0);

            total = userLatesttimebydate.getLt0Uv() + userLatesttimebydate.getLt1Uv() + userLatesttimebydate.getLt2Uv() + userLatesttimebydate.getLt3_7Uv() + userLatesttimebydate.getLt8_15Uv()
                    + userLatesttimebydate.getLt16_30Uv() + userLatesttimebydate.getLt31_90Uv() + userLatesttimebydate.getLt91_180Uv() + userLatesttimebydate.getLt181_365Uv() + userLatesttimebydate.getLt365Uv();


            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("1天内");
            baseUserVisit.setValue(userLatesttimebydate.getLt0Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt0Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("1天前");
            baseUserVisit.setValue(userLatesttimebydate.getLt1Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt1Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("2天前");
            baseUserVisit.setValue(userLatesttimebydate.getLt2Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt2Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("3-7天前");
            baseUserVisit.setValue(userLatesttimebydate.getLt3_7Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt3_7Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("8-15天前");
            baseUserVisit.setValue(userLatesttimebydate.getLt8_15Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt8_15Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("16-30天前");
            baseUserVisit.setValue(userLatesttimebydate.getLt16_30Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt16_30Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("31-90天前");
            baseUserVisit.setValue(userLatesttimebydate.getLt31_90Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt31_90Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("91-180天前");
            baseUserVisit.setValue(userLatesttimebydate.getLt91_180Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt91_180Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("181-365天前");
            baseUserVisit.setValue(userLatesttimebydate.getLt181_365Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt181_365Uv()));
            baseUserVisitList.add(baseUserVisit);

            baseUserVisit = new BaseUserVisit();
            baseUserVisit.setKey("365天以上");
            baseUserVisit.setValue(userLatesttimebydate.getLt365Uv());
            baseUserVisit.setRate(MathUtils.getRateByMultip100(total, userLatesttimebydate.getLt365Uv()));
            baseUserVisitList.add(baseUserVisit);
        }
        return baseUserVisitList;
    }

    private FlowDetail assemblyFlowDetail(BaseDetailbydate baseDetailbydate, BaseDetailbydate totalBaseDetailbydate) {
        FlowDetail flowDetail = new FlowDetail();
        flowDetail.setVisitTime(baseDetailbydate.getVisitTime());
        flowDetail.setPv(baseDetailbydate.getPv());
        flowDetail.setIpCount(baseDetailbydate.getIpCount());
        flowDetail.setVisitCount(baseDetailbydate.getVisitCount());
        flowDetail.setUv(baseDetailbydate.getUv());
        flowDetail.setNewUv(baseDetailbydate.getNewUv());
        flowDetail.setChannel(getLibTypeName(baseDetailbydate.getLib()));
        flowDetail.setAvgPv(0);
        flowDetail.setAvgVisitTime(0);
        flowDetail.setBounceRate(0);
        flowDetail.setPvRate(0.0f);
        flowDetail.setVisitCountRate(0.0f);
        flowDetail.setUvRate(0.0f);
        flowDetail.setNewUvRate(0.0f);
        flowDetail.setIpCountRate(0.0f);
        flowDetail.setVisitTimeRate(0.0f);
        flowDetail.setExitRate(0.23f);

        if (flowDetail.getVisitCount() > 0) {

            float avgPv = baseDetailbydate.getPv() * 1.0f / baseDetailbydate.getVisitCount();
            flowDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

            float avgVisitTime = baseDetailbydate.getVisitTime() * 1.0f / baseDetailbydate.getVisitCount();
            flowDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

            float bounceRate = baseDetailbydate.getBounceCount() * 1.0f / baseDetailbydate.getVisitCount();
            flowDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate * 100)));

        }
        if (totalBaseDetailbydate != null) {
            if (totalBaseDetailbydate.getPv() > 0) {
                float pvRate = baseDetailbydate.getPv() * 1.0f / totalBaseDetailbydate.getPv();
                flowDetail.setPvRate(Float.parseFloat(decimalFormat.get().format(pvRate * 100)));
            }
            if (totalBaseDetailbydate.getVisitCount() > 0) {
                float visitCountRate = baseDetailbydate.getVisitCount() * 1.0f / totalBaseDetailbydate.getVisitCount();
                flowDetail.setVisitCountRate(Float.parseFloat(decimalFormat.get().format(visitCountRate * 100)));
            }
            if (totalBaseDetailbydate.getUv() > 0) {
                float uvRate = baseDetailbydate.getUv() * 1.0f / totalBaseDetailbydate.getUv();
                flowDetail.setUvRate(Float.parseFloat(decimalFormat.get().format(uvRate * 100)));
            }
            if (totalBaseDetailbydate.getNewUv() > 0) {
                float newUrRate = baseDetailbydate.getNewUv() * 1.0f / totalBaseDetailbydate.getUv();
                flowDetail.setNewUvRate(Float.parseFloat(decimalFormat.get().format(newUrRate * 100)));
            }
            if (totalBaseDetailbydate.getIpCount() > 0) {
                float ipCountRate = baseDetailbydate.getIpCount() * 1.0f / totalBaseDetailbydate.getIpCount();
                flowDetail.setIpCountRate(Float.parseFloat(decimalFormat.get().format(ipCountRate * 100)));
            }
            if (totalBaseDetailbydate.getVisitTime() > 0) {
                float visitTimeRate = baseDetailbydate.getVisitTime() * 1.0f / totalBaseDetailbydate.getVisitTime();
                flowDetail.setVisitTimeRate(Float.parseFloat(decimalFormat.get().format(visitTimeRate * 100)));
            }
        }
        return flowDetail;
    }

    private String getLibTypeName(String lib) {
        String libDisplayName = lib;
        if (StringUtils.isNotBlank(libDisplayName)) {
            String key = libDisplayName.toLowerCase(Locale.ROOT);
            if (clklogApiSetting.getLibTypeMap().containsKey(key)) {
                String[] libPair = clklogApiSetting.getLibTypeMap().get(key).split(",");
                libDisplayName = libPair[1];
            }
        }
        return libDisplayName;
    }
}
