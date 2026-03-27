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
import com.zcunsoft.clklog.api.entity.clickhouse.BaseDetailbydate;
import com.zcunsoft.clklog.api.entity.clickhouse.VisituriDetailbydate;
import com.zcunsoft.clklog.api.entity.clickhouse.VisituriSummarybydate;
import com.zcunsoft.clklog.api.handlers.ConstsDataHolder;
import com.zcunsoft.clklog.api.models.ProjectSetting;
import com.zcunsoft.clklog.api.models.enums.SortType;
import com.zcunsoft.clklog.api.models.eventanalysis.enums.DimensionType;
import com.zcunsoft.clklog.api.models.summary.BaseSummaryRequest;
import com.zcunsoft.clklog.api.models.summary.GetVisitUriRequest;
import com.zcunsoft.clklog.api.models.summary.GetVisitUriResponse;
import com.zcunsoft.clklog.api.models.summary.GetVisitUriResponseData;
import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import com.zcunsoft.clklog.api.models.visituri.*;
import com.zcunsoft.clklog.api.models.visituri.enums.SelectOption;
import com.zcunsoft.clklog.api.services.utils.FilterBuildUtils;
import com.zcunsoft.clklog.api.utils.TimeUtils;
import com.zcunsoft.clklog.api.utils.TreeUtils;
import com.zcunsoft.clklog.api.utils.UtilHelper;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 统计服务.
 */
@Service
public class VisituriServiceImpl implements IVisituriService {

    private final NamedParameterJdbcTemplate clickHouseJdbcTemplate;

    private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    private final ClklogApiSetting clklogApiSetting;

    private final ConstsDataHolder constsDataHolder;


    /**
     * Instantiates a new Report service.
     *
     * @param clickHouseJdbcTemplate the click house jdbc template
     * @param clklogApiSetting       the clklog api setting
     * @param constsDataHolder       the consts data holder
     */
    public VisituriServiceImpl(NamedParameterJdbcTemplate clickHouseJdbcTemplate, ClklogApiSetting clklogApiSetting,
                               ConstsDataHolder constsDataHolder) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.clklogApiSetting = clklogApiSetting;
        this.constsDataHolder = constsDataHolder;
    }

    private static final ThreadLocal<DecimalFormat> decimalFormat = ThreadLocal.withInitial(() -> new DecimalFormat("0.####"));

    @Override
    public GetVisitUriResponse getVisitUri(GetVisitUriRequest getVisitUriRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select uri as uri,title as title,sum(pv) as pv from visituri_detail_bydate t";
        String getSummarySql = "select sum(pv) as pv from visituri_detail_bydate t";
        BaseSummaryRequest request = getVisitUriRequest;

        String summaryWhere = buildSummaryWhere(request, paramMap, true, true);

        if (StringUtils.isNotBlank(summaryWhere)) {
            getListSql += " where t.uri <> 'all' and t.title <> 'all' and " + summaryWhere.substring(4);
            getSummarySql += " where t.uri = 'all' and t.title = 'all' and " + summaryWhere.substring(4);
        }
        getListSql += " group by uri,title order by pv desc limit 10";

        List<VisituriSummarybydate> uriList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<VisituriSummarybydate>(VisituriSummarybydate.class));
        VisituriSummarybydate totalVisituriSummarybydate = clickHouseJdbcTemplate.queryForObject(getSummarySql,
                paramMap, new BeanPropertyRowMapper<VisituriSummarybydate>(VisituriSummarybydate.class));
        GetVisitUriResponse response = new GetVisitUriResponse();
        List<GetVisitUriResponseData> visitUriResponseDataList = new ArrayList<>();
        for (VisituriSummarybydate visituriSummarybydate : uriList) {
            GetVisitUriResponseData getVisitUriResponseData = new GetVisitUriResponseData();
            getVisitUriResponseData.setUri(visituriSummarybydate.getUri());
            getVisitUriResponseData.setPv(visituriSummarybydate.getPv());
            getVisitUriResponseData.setPercent(0.0f);
            if (totalVisituriSummarybydate != null && totalVisituriSummarybydate.getPv() > 0) {
                float pvRate = visituriSummarybydate.getPv() * 1.0f / totalVisituriSummarybydate.getPv();
                getVisitUriResponseData.setPercent(Float.parseFloat(decimalFormat.get().format(pvRate)));
            }
            getVisitUriResponseData.setChannel(visituriSummarybydate.getLib());
            getVisitUriResponseData.setTitle(visituriSummarybydate.getTitle());
            visitUriResponseDataList.add(getVisitUriResponseData);
        }
        response.setData(visitUriResponseDataList);
        return response;
    }

    @Override
    public GetVisitUriTotalResponse getVisitUriTotal(GetVisitUriDetailRequest getVisitUriDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getVisitUriSql = "select sum(pv) as pv,sum(uv) as uv,sum(new_uv) as newUv,sum(down_pv_count) as downPvCount,sum(exit_count) as exitCount,sum(visit_count) as visitCount,sum(visit_time) as visitTime,sum(bounce_count) as bounceCount,sum(ip_count) as ipCount from visituri_detail_bydate t ";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getVisitUriDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitUriDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitUriDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitUriDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitUriDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitUriDetailRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getVisitUriDetailRequest.getVisitorType(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getVisitUriSql += " where uri = 'all' and title='all' and uri_path='all' and " + where.substring(4);
        }

        VisituriDetailbydate visituriDetailbydate = clickHouseJdbcTemplate.queryForObject(getVisitUriSql, paramMap,
                new BeanPropertyRowMapper<VisituriDetailbydate>(VisituriDetailbydate.class));

        GetVisitUriTotalResponse response = new GetVisitUriTotalResponse();
        VisitUriTotal visitUriTotal = new VisitUriTotal();
        if (visituriDetailbydate != null) {
            visitUriTotal.setUv(visituriDetailbydate.getUv());
            visitUriTotal.setPv(visituriDetailbydate.getPv());
            visitUriTotal.setExitCount(visituriDetailbydate.getExitCount());
            visitUriTotal.setDownPvCount(visituriDetailbydate.getDownPvCount());

            visitUriTotal.setBounceRate(0f);
            if (visituriDetailbydate.getVisitCount() > 0) {
                float bounceRate = visituriDetailbydate.getBounceCount() * 1.0f / visituriDetailbydate.getVisitCount();
                visitUriTotal.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
            }
            visitUriTotal.setAvgVisitTime(0f);
            if (visituriDetailbydate.getPv() > 0) {
                float avgVisitTime = visituriDetailbydate.getVisitTime() * 1.0f / visituriDetailbydate.getPv();
                visitUriTotal.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

            }
        }

        response.setData(visitUriTotal);
        return response;
    }

    @Override
    public GetVisitUriDetailPageResponse getVisitUriDetailList(
            GetVisitUriDetailPageRequest getVisitUriDetailPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count,sum(down_pv_count) as down_pv_count,sum(exit_count) as exit_count,sum(entry_count) as entry_count from visituri_detail_bydate t";
        String getListSql = "select t.uri as uri,t.uri_path as uri_path,t.title as title," + selectSql;
        String getSummarySql = "select " + selectSql;
        String getCountSql = "select countDistinct(t.uri,t.title,t.uri_path) from visituri_detail_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getVisitUriDetailPageRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitUriDetailPageRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitUriDetailPageRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitUriDetailPageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitUriDetailPageRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitUriDetailPageRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getVisitUriDetailPageRequest.getVisitorType(), paramMap, where);


        if (StringUtils.isNotBlank(getVisitUriDetailPageRequest.getUriPath())) {
            if (getVisitUriDetailPageRequest.isNeedFuzzySearchUriPath()) {
                where += " and t.uri_path like :uri_path||'%'";
            } else {
                where += " and t.uri_path=:uri_path";
            }

            String host = extractHost(getVisitUriDetailPageRequest.getUriPath());
            if (StringUtils.isNotBlank(host)) {
                paramMap.addValue("host", host);
                where += " and t.host=:host";
            }
            paramMap.addValue("uri_path", getVisitUriDetailPageRequest.getUriPath().substring(host.length()));
        }

        if (StringUtils.isNotBlank(getVisitUriDetailPageRequest.getSearchParam())) {
            String parsedUrl = UtilHelper.parseUrl(getVisitUriDetailPageRequest.getSearchParam(), getVisitUriDetailPageRequest.getProjectName(),
                    constsDataHolder.getHtProjectSetting());
            where += " and (t.uri like :uri or t.title like :uri)";
            paramMap.addValue("uri", "%" + parsedUrl + "%");
        }
        SelectOption selectOption = SelectOption.fromCode(getVisitUriDetailPageRequest.getSelectOption());
        switch (selectOption) {
            case Entry:
                where += " and t.entry_count > 0 ";
                break;
            case Exit:
                where += " and t.exit_count > 0 ";
                break;
            default:
        }
        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.uri <> 'all' and t.uri_path <> 'all' and t.title <> 'all' and t.pv>0 and " + where;
            getSummarySql += " where t.uri = 'all' and t.uri_path = 'all' and t.title = 'all' and t.pv>0 and " + where;
            getCountSql += " where t.uri <> 'all' and t.uri_path <> 'all' and t.title <> 'all' and t.pv>0 and " + where;
        }
        getListSql += " group by t.uri,t.title,t.uri_path";
        String sortSql = SortType.getSortSql(SortType.VisitUriDetail, getVisitUriDetailPageRequest.getSortName(),
                getVisitUriDetailPageRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit "
                + (getVisitUriDetailPageRequest.getPageNum() - 1) * getVisitUriDetailPageRequest.getPageSize() + ","
                + getVisitUriDetailPageRequest.getPageSize();

        List<VisituriDetailbydate> visitUriDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<VisituriDetailbydate>(VisituriDetailbydate.class));

        List<VisituriDetailbydate> summartVisitUriDetailbydateList = clickHouseJdbcTemplate.query(getSummarySql,
                paramMap, new BeanPropertyRowMapper<VisituriDetailbydate>(VisituriDetailbydate.class));

        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);

        VisituriDetailbydate totalVisituriDetailbydate = null;
        if (summartVisitUriDetailbydateList.size() > 0) {
            totalVisituriDetailbydate = summartVisitUriDetailbydateList.get(0);
        }

        List<VisitUriDetail> visitUriDetailList = new ArrayList<>();

        GetVisitUriDetailPageResponse response = new GetVisitUriDetailPageResponse();
        GetVisitUriDetailPageResponseData responseData = new GetVisitUriDetailPageResponseData();
        for (VisituriDetailbydate visituriDetailbydate : visitUriDetailbydateList) {
            VisitUriDetail visitUriDetail = new VisitUriDetail();
            visitUriDetail.setVisitCount(visituriDetailbydate.getVisitCount());
            visitUriDetail.setVisitTime(Float.valueOf(visituriDetailbydate.getVisitTime()));
            visitUriDetail.setAvgVisitTime(0);
            visitUriDetail.setPvRate(0);
            if (visituriDetailbydate.getPv() > 0) {
                float avgVisitTime = visituriDetailbydate.getVisitTime() * 1.0f / visituriDetailbydate.getPv();
                visitUriDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                float pvRate = visituriDetailbydate.getPv() * 1.0f / visituriDetailbydate.getPv();
                visitUriDetail.setPvRate(Float.parseFloat(decimalFormat.get().format(pvRate)));
            }

            visitUriDetail.setEntryCount(visituriDetailbydate.getEntryCount());
            visitUriDetail.setExitCount(visituriDetailbydate.getExitCount());
            visitUriDetail.setDownPvCount(visituriDetailbydate.getDownPvCount());
            visitUriDetail.setExitRate(0);
            visitUriDetail.setBounceRate(0);
            visitUriDetail.setAvgPv(0);
            if (visituriDetailbydate.getVisitCount() > 0) {
                float exitRate = visituriDetailbydate.getExitCount() * 1.0f / visituriDetailbydate.getVisitCount();
                visitUriDetail.setExitRate(Float.parseFloat(decimalFormat.get().format(exitRate)));

                float bounceRate = visituriDetailbydate.getBounceCount() * 1.0f / visituriDetailbydate.getVisitCount();
                visitUriDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));

                float avgPv = visituriDetailbydate.getPv() * 1.0f / visituriDetailbydate.getVisitCount();
                visitUriDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
            }
            visitUriDetail.setIpCount(visituriDetailbydate.getIpCount());
            visitUriDetail.setPv(visituriDetailbydate.getPv());
            visitUriDetail.setUri(visituriDetailbydate.getUri());
            visitUriDetail.setUv(visituriDetailbydate.getUv());
            visitUriDetail.setNewUv(visituriDetailbydate.getNewUv());
            visitUriDetail.setNewUvRate(0);
            if (visituriDetailbydate.getUv() > 0) {
                float newUrRate = visituriDetailbydate.getNewUv() * 1.0f / visituriDetailbydate.getUv();
                visitUriDetail.setNewUvRate(Float.parseFloat(decimalFormat.get().format(newUrRate)));
            }

            visitUriDetail.setTitle(visituriDetailbydate.getTitle());
            visitUriDetail.setUriPath(visituriDetailbydate.getUriPath());
            visitUriDetailList.add(visitUriDetail);
        }
        responseData.setRows(visitUriDetailList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetVisitUriTotalResponse getVisitUriDetailTotal(GetVisitUriDetailTotalRequest getVisitUriTrendRequest) {
        GetVisitUriTotalResponse response = new GetVisitUriTotalResponse();
        if (StringUtils.isAnyEmpty(getVisitUriTrendRequest.getUri(), getVisitUriTrendRequest.getTitle())) {
            return response;
        }
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getVisitUriSql = "select sum(pv) as pv,sum(uv) as uv,sum(new_uv) as newUv,sum(visit_count) as visitCount,sum(visit_time) as visitTime,sum(bounce_count) as bounceCount,sum(ip_count) as ipCount,sum(entry_count) as entryCount,sum(exit_count) as exitCount,sum(down_pv_count) as downPvCount from visituri_detail_bydate t ";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getVisitUriTrendRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitUriTrendRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitUriTrendRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitUriTrendRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitUriTrendRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitUriTrendRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getVisitUriTrendRequest.getVisitorType(), paramMap, where);
        where = buildUriFilter(getVisitUriTrendRequest.getUri(), paramMap, where);
        where = buildTitleFilter(getVisitUriTrendRequest.getTitle(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getVisitUriSql += " where " + where.substring(4);
        }

        VisituriDetailbydate visituriDetailbydate = clickHouseJdbcTemplate.queryForObject(getVisitUriSql, paramMap,
                new BeanPropertyRowMapper<VisituriDetailbydate>(VisituriDetailbydate.class));

        VisitUriTotal visitUriTotal = new VisitUriTotal();
        if (visituriDetailbydate != null) {
            visitUriTotal.setUv(visituriDetailbydate.getUv());
            visitUriTotal.setPv(visituriDetailbydate.getPv());
            visitUriTotal.setEntryCount(visituriDetailbydate.getEntryCount());
            visitUriTotal.setExitCount(visituriDetailbydate.getExitCount());
            visitUriTotal.setDownPvCount(visituriDetailbydate.getDownPvCount());
            FlowDetail flowDetail = assemblyFlowDetail(visituriDetailbydate, null);
            visitUriTotal.setBounceRate(flowDetail.getBounceRate());
            visitUriTotal.setVisitTime(visituriDetailbydate.getVisitTime());
            visitUriTotal.setAvgVisitTime(0);
            if (visituriDetailbydate.getPv() > 0) {
                float avgVisitTime = visituriDetailbydate.getVisitTime() * 1.0f / visituriDetailbydate.getPv();
                visitUriTotal.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));
            }
        }
        response.setData(visitUriTotal);
        return response;
    }

    @Override
    public GetVisitUriDetailTrendResponse getVisitUriDetailTrend(
            GetVisitUriDetailTrendRequest getVisitUriTrendDetailRequest) {
        GetVisitUriDetailTrendResponse response = new GetVisitUriDetailTrendResponse();
        if (StringUtils.isAnyEmpty(getVisitUriTrendDetailRequest.getUri(), getVisitUriTrendDetailRequest.getTitle())) {
            return response;
        }
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getVisitUriListSql = "select stat_date as stat_date,sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count,sum(entry_count) as entry_count,sum(exit_count) as exit_count,sum(down_pv_count) as down_pv_count from visituri_detail_bydate t";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getVisitUriTrendDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitUriTrendDetailRequest.getStartTime(), paramMap,
                where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitUriTrendDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitUriTrendDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitUriTrendDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitUriTrendDetailRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getVisitUriTrendDetailRequest.getVisitorType(), paramMap,
                where);
        where = buildUriFilter(getVisitUriTrendDetailRequest.getUri(), paramMap, where);
        where = buildTitleFilter(getVisitUriTrendDetailRequest.getTitle(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getVisitUriListSql += " where  " + where;
        }
        getVisitUriListSql += " group by t.stat_date order by stat_date ";

        List<VisituriDetailbydate> visitUriDetailbydateList = clickHouseJdbcTemplate.query(getVisitUriListSql, paramMap,
                new BeanPropertyRowMapper<VisituriDetailbydate>(VisituriDetailbydate.class));

        Timestamp startTime = FilterBuildUtils.transformFilterTime(getVisitUriTrendDetailRequest.getStartTime(), true,
                getVisitUriTrendDetailRequest.getTimeType());
        Timestamp endTime = FilterBuildUtils.transformFilterTime(getVisitUriTrendDetailRequest.getEndTime(), false,
                getVisitUriTrendDetailRequest.getTimeType());
        List<VisitUriDetailTrend> visitUriDetailList = null;
        if (DimensionType.day.getValue().equalsIgnoreCase(getVisitUriTrendDetailRequest.getTimeType())) {
            visitUriDetailList = getVisituriDetailTrendByDate(visitUriDetailbydateList, startTime, endTime);
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getVisitUriTrendDetailRequest.getTimeType())) {
            visitUriDetailList = getVisituriDetailTrendByWeek(visitUriDetailbydateList, startTime, endTime);
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getVisitUriTrendDetailRequest.getTimeType())) {
            visitUriDetailList = getVisituriDetailTrendByMonth(visitUriDetailbydateList, startTime, endTime);
        }
        response.setData(visitUriDetailList);
        return response;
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
        flowDetail.setExitRate(0.0f);
        flowDetail.setEntryRate(0.0f);
        flowDetail.setDownPvRate(0.0f);
        if (flowDetail.getVisitCount() > 0) {

            float avgPv = baseDetailbydate.getPv() * 1.0f / baseDetailbydate.getVisitCount();
            flowDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

            float avgVisitTime = baseDetailbydate.getVisitTime() * 1.0f / baseDetailbydate.getVisitCount();
            flowDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

            float bounceRate = baseDetailbydate.getBounceCount() * 1.0f / baseDetailbydate.getVisitCount();
            flowDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));

        }
        if (totalBaseDetailbydate != null) {
            if (totalBaseDetailbydate.getPv() > 0) {
                float pvRate = baseDetailbydate.getPv() * 1.0f / totalBaseDetailbydate.getPv();
                flowDetail.setPvRate(Float.parseFloat(decimalFormat.get().format(pvRate)));
            }
            if (totalBaseDetailbydate.getVisitCount() > 0) {
                float visitCountRate = baseDetailbydate.getVisitCount() * 1.0f / totalBaseDetailbydate.getVisitCount();
                flowDetail.setVisitCountRate(Float.parseFloat(decimalFormat.get().format(visitCountRate)));
            }
            if (totalBaseDetailbydate.getUv() > 0) {
                float uvRate = baseDetailbydate.getUv() * 1.0f / totalBaseDetailbydate.getUv();
                flowDetail.setUvRate(Float.parseFloat(decimalFormat.get().format(uvRate)));
            }
            if (totalBaseDetailbydate.getUv() > 0) {
                float newUrRate = baseDetailbydate.getNewUv() * 1.0f / totalBaseDetailbydate.getUv();
                flowDetail.setNewUvRate(Float.parseFloat(decimalFormat.get().format(newUrRate)));
            }
            if (totalBaseDetailbydate.getIpCount() > 0) {
                float ipCountRate = baseDetailbydate.getIpCount() * 1.0f / totalBaseDetailbydate.getIpCount();
                flowDetail.setIpCountRate(Float.parseFloat(decimalFormat.get().format(ipCountRate)));
            }
            if (totalBaseDetailbydate.getVisitTime() > 0) {
                float visitTimeRate = baseDetailbydate.getVisitTime() * 1.0f / totalBaseDetailbydate.getVisitTime();
                flowDetail.setVisitTimeRate(Float.parseFloat(decimalFormat.get().format(visitTimeRate)));
            }
        }
        return flowDetail;
    }

    private String buildUriFilter(String uri, MapSqlParameterSource paramMap, String where) {
        if (StringUtils.isNotBlank(uri)) {
            where += " and t.uri=:uri";
            paramMap.addValue("uri", uri);
        }
        return where;
    }

    private String buildTitleFilter(String title, MapSqlParameterSource paramMap, String where) {
        if (StringUtils.isNotBlank(title)) {
            where += " and t.title=:title";
            paramMap.addValue("title", title);
        }
        return where;
    }

    @Override
    public GetVisitUriPathTreeTotalResponse getVisitUriPathTreeTotal(
            GetVisitUriDetailRequest getVisitUriDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count,sum(down_pv_count) as down_pv_count,sum(exit_count) as exit_count,sum(entry_count) as entry_count from visituri_detail_bydate t";
        String getListSql = "select t.uri_path as uri,t.host," + selectSql;

        String where = "";
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitUriDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitUriDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildChannelFilter(getVisitUriDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitUriDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitUriDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitUriDetailRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getVisitUriDetailRequest.getVisitorType(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.uri <> 'all' and t.uri <> '未取到' and  t.uri <> 'N/A' and " + where;
        }
        getListSql += " group by t.uri_path,t.host order by t.uri_path";

        List<VisituriDetailbydate> visitUriDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<VisituriDetailbydate>(VisituriDetailbydate.class));

        List<VisitUriPathDetail> visitUriDetailList = new ArrayList<>();

        GetVisitUriPathTreeTotalResponse response = new GetVisitUriPathTreeTotalResponse();

        for (VisituriDetailbydate visituriDetailbydate : visitUriDetailbydateList) {

            VisitUriPathDetail visitUriDetail = new VisitUriPathDetail();
            visitUriDetail.setAvgVisitTime(0);
            visitUriDetail.setVisitTime(visituriDetailbydate.getVisitTime());
            if (visituriDetailbydate.getPv() > 0) {
                float avgVisitTime = visituriDetailbydate.getVisitTime() * 1.0f / visituriDetailbydate.getPv();
                visitUriDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));
            }
            visitUriDetail.setEntryCount(visituriDetailbydate.getEntryCount());
            visitUriDetail.setExitCount(visituriDetailbydate.getExitCount());
            if (visituriDetailbydate.getVisitCount() > 0) {
                float exitRate = visituriDetailbydate.getExitCount() * 1.0f / visituriDetailbydate.getVisitCount();
                visitUriDetail.setExitRate(Float.parseFloat(decimalFormat.get().format(exitRate)));
            }
            visitUriDetail.setIpCount(visituriDetailbydate.getIpCount());
            visitUriDetail.setPv(visituriDetailbydate.getPv());
            visitUriDetail.setUri(visituriDetailbydate.getUri());
            visitUriDetail.setUv(visituriDetailbydate.getUv());
            visitUriDetail.setDownPvCount(visituriDetailbydate.getDownPvCount());
            SplitUriPathInfo splitUriPathInfo = TreeUtils.splitUriPath(visituriDetailbydate.getUri());
            List<String> pathArr = new ArrayList<>(Arrays.asList(splitUriPathInfo.getUriPathArr()));
            visitUriDetail.setPathList(pathArr);
            visitUriDetail.setPathLength(visitUriDetail.getPathList().size());
            visitUriDetail.setHost(visituriDetailbydate.getHost());
            visitUriDetailList.add(visitUriDetail);
        }
        List<VisitUriTreeStatData> visitUriTreeStatDataList = new ArrayList<>();
        List<String> hostList = visitUriDetailList.stream().map(VisitUriPathDetail::getHost).distinct()
                .collect(Collectors.toList());
        if (constsDataHolder.getHtProjectSetting().containsKey(getVisitUriDetailRequest.getProjectName())) {
            ProjectSetting setting = constsDataHolder.getHtProjectSetting().get(getVisitUriDetailRequest.getProjectName());
            if (StringUtils.isNotBlank(setting.getRootUrls())) {
                List<String> rootUrlList = Arrays.asList(setting.getRootUrls().split(",", -1));
                hostList = hostList.stream().filter(rootUrlList::contains)
                        .collect(Collectors.toList());
            }
        }
        for (String host : hostList) {
            List<String> pathList = visitUriDetailList.stream().filter(f -> f.getHost().equalsIgnoreCase(host)).map(VisitUriPathDetail::getUri).collect(Collectors.toList());
            List<UriPathNode> nodeTree = TreeUtils.buildTree(pathList, host);

            List<UriPathNode> rootTree = new ArrayList<>();
            UriPathNode uriPathNode = new UriPathNode();
            uriPathNode.setParentUriPath("");
            uriPathNode.setUriPath("");
            uriPathNode.setSegment("");
            uriPathNode.setLeaves(nodeTree);
            uriPathNode.setSplitChar("");
            uriPathNode.setOriginalUriPath(new ArrayList<>());
            for (UriPathNode leafNode : nodeTree) {
                uriPathNode.getOriginalUriPath().addAll(leafNode.getOriginalUriPath());
            }
            rootTree.add(uriPathNode);
            List<VisitUriTreeStatData> list = statLeafNode(visitUriDetailList, host, rootTree);
            visitUriTreeStatDataList.addAll(list);
        }
        response.setData(visitUriTreeStatDataList);
        return response;
    }

    private List<VisitUriTreeStatData> statLeafNode(List<VisitUriPathDetail> visitUriDetailList, String host, List<UriPathNode> nodeTree) {
        List<VisitUriTreeStatData> visitUriTreeStatDataList = new ArrayList<>();
        for (UriPathNode uriPathNode : nodeTree) {
            List<VisitUriPathDetail> subList = visitUriDetailList.stream().filter(f -> uriPathNode.getOriginalUriPath().contains(f.getUri())).collect(Collectors.toList());

            List<VisitUriTreeStatData> validLeaf = statLeafNode(visitUriDetailList, host, uriPathNode.getLeaves());

            VisitUriTreeStatData rootStatData = new VisitUriTreeStatData();
            if (uriPathNode.isStartSplitChar()) {
                rootStatData.setPath(uriPathNode.getSplitChar() + uriPathNode.getUriPath());
            } else {
                rootStatData.setPath(uriPathNode.getUriPath());
            }
            rootStatData.setUri(host + rootStatData.getPath());
            rootStatData.setHost(host);
            rootStatData.setLeafUri(validLeaf);
            rootStatData.setSegment(uriPathNode.getSegment());
            VisitUriPathDetail rootDetail = new VisitUriPathDetail();
            rootDetail.setUri(rootStatData.getUri());
            rootDetail.setHost(host);
            for (VisitUriPathDetail leafUriStat : subList) {
                rootDetail.setPv(rootDetail.getPv() + leafUriStat.getPv());
                rootDetail.setUv(rootDetail.getUv() + leafUriStat.getUv());
                rootDetail.setIpCount(rootDetail.getIpCount() + leafUriStat.getIpCount());
                rootDetail.setExitCount(rootDetail.getExitCount() + leafUriStat.getExitCount());
                rootDetail.setExitRate(rootDetail.getExitRate() + leafUriStat.getExitRate());
                rootDetail.setEntryCount(rootDetail.getEntryCount() + leafUriStat.getEntryCount());
                rootDetail.setVisitTime(rootDetail.getVisitTime() + leafUriStat.getVisitTime());

                if (rootDetail.getPv() > 0) {
                    float avgVisitTime = rootDetail.getVisitTime() * 1.0f / rootDetail.getPv();
                    rootDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));
                }

                rootDetail.setDownPvCount(rootDetail.getDownPvCount() + leafUriStat.getDownPvCount());
            }

            rootStatData.setDetail(rootDetail);
            visitUriTreeStatDataList.add(rootStatData);
        }
        return visitUriTreeStatDataList;
    }

    @Override
    public GetVisitUriListOfUriPathResponse getVisitUriListOfUriPath(
            GetVisitUriListOfUriPathRequest getVisitUriListOfUriPathRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select title,uri,sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count,sum(down_pv_count) as down_pv_count,sum(exit_count) as exit_count,sum(entry_count) as entry_count from visituri_detail_bydate t";

        String where = "";
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitUriListOfUriPathRequest.getStartTime(), paramMap,
                where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitUriListOfUriPathRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildChannelFilter(getVisitUriListOfUriPathRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitUriListOfUriPathRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitUriListOfUriPathRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitUriListOfUriPathRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getVisitUriListOfUriPathRequest.getVisitorType(), paramMap,
                where);
        String host = extractHost(getVisitUriListOfUriPathRequest.getUriPath());
        if (StringUtils.isNotBlank(host)) {
            paramMap.addValue("host", host);
            where += " and t.host=:host";
        }
        where += " and t.uri_path=:uri_path";
        paramMap.addValue("uri_path", getVisitUriListOfUriPathRequest.getUriPath().substring(host.length()));

        where += " and t.pv>0";
        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where " + where + " and t.uri <> 'all'";
        }
        getListSql += " group by title,uri order by pv desc limit 10";

        List<VisituriDetailbydate> visitUriDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<VisituriDetailbydate>(VisituriDetailbydate.class));

        List<VisitUriDetail> visitUriDetailList = new ArrayList<>();

        GetVisitUriListOfUriPathResponse response = new GetVisitUriListOfUriPathResponse();

        for (VisituriDetailbydate visituriDetailbydate : visitUriDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(visituriDetailbydate, visituriDetailbydate);
            VisitUriDetail visitUriDetail = new VisitUriDetail();
            visitUriDetail.setAvgVisitTime(flowDetail.getAvgVisitTime());
            visitUriDetail.setEntryCount(visituriDetailbydate.getEntryCount());
            visitUriDetail.setExitCount(visituriDetailbydate.getExitCount());
            if (visituriDetailbydate.getVisitCount() > 0) {
                float exitRate = visituriDetailbydate.getExitCount() * 1.0f / visituriDetailbydate.getVisitCount();
                visitUriDetail.setExitRate(Float.parseFloat(decimalFormat.get().format(exitRate)));
            }
            visitUriDetail.setIpCount(visituriDetailbydate.getIpCount());
            visitUriDetail.setPv(visituriDetailbydate.getPv());
            visitUriDetail.setUri(visituriDetailbydate.getUri());
            visitUriDetail.setUv(visituriDetailbydate.getUv());
            visitUriDetail.setDownPvCount(visituriDetailbydate.getDownPvCount());
            visitUriDetail.setTitle(visituriDetailbydate.getTitle());
            visitUriDetail.setUriPath(visituriDetailbydate.getUriPath());
            visitUriDetailList.add(visitUriDetail);
        }

        response.setData(visitUriDetailList);
        return response;
    }

    private String extractHost(String url) {
        Pattern pattern = Pattern.compile("(http|https)://(www.)?(\\w+(\\.)?)+");
        String host = "";
        Matcher hostMatcher = pattern.matcher(url);
        if (hostMatcher.find()) {
            host = hostMatcher.group();
        }
        return host;
    }

    /**
     * Gets visituri detail trend by date.
     *
     * @param visitUriDetailbydateList the visit uri detailbydate list
     * @param startTime                the start time
     * @param endTime                  the end time
     * @return the visituri detail trend by date
     */
    public List<VisitUriDetailTrend> getVisituriDetailTrendByDate(List<VisituriDetailbydate> visitUriDetailbydateList,
                                                                  Timestamp startTime, Timestamp endTime) {
        List<VisitUriDetailTrend> visitUriDetailList = new ArrayList<>();

        Timestamp tmpTime = startTime;
        do {
            VisitUriDetailTrend visitUriDetailTrend = new VisitUriDetailTrend();
            visitUriDetailTrend.setStatTime(this.yMdFORMAT.get().format(tmpTime));
            Timestamp statDate = tmpTime;

            Optional<VisituriDetailbydate> optionalVisituriDetailbydate = visitUriDetailbydateList.stream()
                    .filter(f -> f.getStatDate().equals(statDate)).findAny();
            if (optionalVisituriDetailbydate.isPresent()) {
                VisituriDetailbydate visituriDetailbydate = optionalVisituriDetailbydate.get();

                visitUriDetailTrend.setAvgVisitTime(0);
                if (visituriDetailbydate.getPv() > 0) {
                    float avgVisitTime = visituriDetailbydate.getVisitTime() * 1.0f / visituriDetailbydate.getPv();
                    visitUriDetailTrend.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                }
                visitUriDetailTrend.setVisitCount(visituriDetailbydate.getVisitCount());
                visitUriDetailTrend.setIpCount(visituriDetailbydate.getIpCount());
                visitUriDetailTrend.setPv(visituriDetailbydate.getPv());
                visitUriDetailTrend.setUv(visituriDetailbydate.getUv());
                visitUriDetailTrend.setEntryCount(visituriDetailbydate.getEntryCount());
                visitUriDetailTrend.setExitCount(visituriDetailbydate.getExitCount());
                if (visitUriDetailTrend.getVisitCount() > 0) {
                    float exitRate = visituriDetailbydate.getExitCount() * 1.0f / visitUriDetailTrend.getVisitCount();
                    visitUriDetailTrend.setExitRate(Float.parseFloat(decimalFormat.get().format(exitRate)));
                }
                visitUriDetailTrend.setDownPvCount(visituriDetailbydate.getDownPvCount());
            }
            visitUriDetailList.add(visitUriDetailTrend);
            tmpTime = new Timestamp(tmpTime.getTime() + DateUtils.MILLIS_PER_DAY);
        } while (tmpTime.getTime() <= endTime.getTime());
        return visitUriDetailList;
    }

    /**
     * Gets visituri detail trend by week.
     *
     * @param visitUriDetailbydateList the visit uri detailbydate list
     * @param startTime                the start time
     * @param endTime                  the end time
     * @return the visituri detail trend by week
     */
    public List<VisitUriDetailTrend> getVisituriDetailTrendByWeek(List<VisituriDetailbydate> visitUriDetailbydateList,
                                                                  Timestamp startTime, Timestamp endTime) {
        List<VisitUriDetailTrend> visitUriDetailList = new ArrayList<>();

        Timestamp tmpTime = startTime;
        int j = 0;
        do {
            long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(tmpTime);
            if (weekframe[0] < startTime.getTime()) {
                weekframe[0] = startTime.getTime();
            }
            if (weekframe[1] > endTime.getTime()) {
                weekframe[1] = endTime.getTime();
            }

            VisitUriDetailTrend weekVisitorTrendDetail = new VisitUriDetailTrend();
            String statTime = yMdFORMAT.get().format(new Timestamp(weekframe[0]));
            if (weekframe[1] != weekframe[0]) {
                statTime += " ~ " + yMdFORMAT.get().format(new Timestamp(weekframe[1]));
            }
            weekVisitorTrendDetail.setStatTime(statTime);
            weekVisitorTrendDetail.setPv(0L);
            weekVisitorTrendDetail.setVisitCount(0L);
            weekVisitorTrendDetail.setIpCount(0L);
            weekVisitorTrendDetail.setUv(0L);
            weekVisitorTrendDetail.setAvgVisitTime(0);
            weekVisitorTrendDetail.setEntryCount(0L);
            int totalVisitTime = 0;

            for (int i = j; i < visitUriDetailbydateList.size(); i++) {
                VisituriDetailbydate visituriDetailbydate = visitUriDetailbydateList.get(i);
                Timestamp statDate = visituriDetailbydate.getStatDate();
                long lStatDate = statDate.getTime();
                if (lStatDate >= weekframe[0] && lStatDate <= weekframe[1]) {
                    weekVisitorTrendDetail.setPv(weekVisitorTrendDetail.getPv() + visituriDetailbydate.getPv());
                    weekVisitorTrendDetail
                            .setIpCount(weekVisitorTrendDetail.getIpCount() + visituriDetailbydate.getIpCount());
                    weekVisitorTrendDetail.setVisitCount(
                            weekVisitorTrendDetail.getVisitCount() + visituriDetailbydate.getVisitCount());
                    weekVisitorTrendDetail.setUv(weekVisitorTrendDetail.getUv() + visituriDetailbydate.getUv());
                    weekVisitorTrendDetail
                            .setEntryCount(weekVisitorTrendDetail.getPv() + visituriDetailbydate.getEntryCount());
                    weekVisitorTrendDetail
                            .setExitCount(weekVisitorTrendDetail.getExitCount() + visituriDetailbydate.getExitCount());
                    weekVisitorTrendDetail.setDownPvCount(
                            weekVisitorTrendDetail.getDownPvCount() + visituriDetailbydate.getDownPvCount());
                    totalVisitTime += visituriDetailbydate.getVisitTime();
                    j++;
                }
                if (lStatDate > weekframe[1]) {
                    break;
                }
            }

            if (weekVisitorTrendDetail.getPv() > 0) {
                float avgVisitTime = totalVisitTime * 1.0f / weekVisitorTrendDetail.getPv();
                weekVisitorTrendDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));
            }
            if (weekVisitorTrendDetail.getVisitCount() > 0) {
                float exitRate = weekVisitorTrendDetail.getExitCount() * 1.0f / weekVisitorTrendDetail.getVisitCount();
                weekVisitorTrendDetail.setExitRate(Float.parseFloat(decimalFormat.get().format(exitRate)));
            }

            visitUriDetailList.add(weekVisitorTrendDetail);
            tmpTime = new Timestamp(weekframe[1] + DateUtils.MILLIS_PER_DAY);
        } while (tmpTime.getTime() <= endTime.getTime());
        return visitUriDetailList;
    }

    /**
     * Gets visituri detail trend by month.
     *
     * @param visitUriDetailbydateList the visit uri detailbydate list
     * @param startTime                the start time
     * @param endTime                  the end time
     * @return the visituri detail trend by month
     */
    public List<VisitUriDetailTrend> getVisituriDetailTrendByMonth(List<VisituriDetailbydate> visitUriDetailbydateList,
                                                                   Timestamp startTime, Timestamp endTime) {
        List<VisitUriDetailTrend> visitUriDetailList = new ArrayList<>();

        Timestamp tmpTime = startTime;
        int j = 0;
        do {
            long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(tmpTime);
            if (monthframe[0] < startTime.getTime()) {
                monthframe[0] = startTime.getTime();
            }
            if (monthframe[1] > endTime.getTime()) {
                monthframe[1] = endTime.getTime();
            }

            VisitUriDetailTrend monthVisitorTrendDetail = new VisitUriDetailTrend();
            String statTime = yMdFORMAT.get().format(new Timestamp(monthframe[0]));
            if (monthframe[1] != monthframe[0]) {
                statTime += " ~ " + yMdFORMAT.get().format(new Timestamp(monthframe[1]));
            }
            monthVisitorTrendDetail.setStatTime(statTime);
            monthVisitorTrendDetail.setPv(0L);
            monthVisitorTrendDetail.setVisitCount(0L);
            monthVisitorTrendDetail.setIpCount(0L);
            monthVisitorTrendDetail.setUv(0L);
            monthVisitorTrendDetail.setAvgVisitTime(0);
            monthVisitorTrendDetail.setEntryCount(0L);
            int totalVisitTime = 0;

            for (int i = j; i < visitUriDetailbydateList.size(); i++) {
                VisituriDetailbydate visituriDetailbydate = visitUriDetailbydateList.get(i);
                Timestamp statDate = visituriDetailbydate.getStatDate();
                long lStatDate = statDate.getTime();
                if (lStatDate >= monthframe[0] && lStatDate <= monthframe[1]) {
                    monthVisitorTrendDetail.setPv(monthVisitorTrendDetail.getPv() + visituriDetailbydate.getPv());
                    monthVisitorTrendDetail
                            .setIpCount(monthVisitorTrendDetail.getIpCount() + visituriDetailbydate.getIpCount());
                    monthVisitorTrendDetail.setVisitCount(
                            monthVisitorTrendDetail.getVisitCount() + visituriDetailbydate.getVisitCount());
                    monthVisitorTrendDetail.setUv(monthVisitorTrendDetail.getUv() + visituriDetailbydate.getUv());
                    monthVisitorTrendDetail
                            .setEntryCount(monthVisitorTrendDetail.getPv() + visituriDetailbydate.getEntryCount());
                    monthVisitorTrendDetail
                            .setExitCount(monthVisitorTrendDetail.getExitCount() + visituriDetailbydate.getExitCount());
                    monthVisitorTrendDetail.setDownPvCount(
                            monthVisitorTrendDetail.getDownPvCount() + visituriDetailbydate.getDownPvCount());
                    totalVisitTime += visituriDetailbydate.getVisitTime();
                    j++;
                }
                if (lStatDate > monthframe[1]) {
                    break;
                }
            }

            if (monthVisitorTrendDetail.getPv() > 0) {
                float avgVisitTime = totalVisitTime * 1.0f / monthVisitorTrendDetail.getPv();
                monthVisitorTrendDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));
            }

            if (monthVisitorTrendDetail.getVisitCount() > 0) {
                float exitRate = monthVisitorTrendDetail.getExitCount() * 1.0f
                        / monthVisitorTrendDetail.getVisitCount();
                monthVisitorTrendDetail.setExitRate(Float.parseFloat(decimalFormat.get().format(exitRate)));
            }

            visitUriDetailList.add(monthVisitorTrendDetail);
            tmpTime = new Timestamp(monthframe[1] + DateUtils.MILLIS_PER_DAY);
        } while (tmpTime.getTime() <= endTime.getTime());
        return visitUriDetailList;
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

    private String buildSummaryWhere(BaseSummaryRequest baseSummaryRequest, MapSqlParameterSource paramMap,
                                     boolean needFilterVisitorType, boolean needFilterArea) {
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(baseSummaryRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(baseSummaryRequest.getStartTime(), paramMap, where,
                baseSummaryRequest.getTimeType());
        where = FilterBuildUtils.buildStatDateEndFilter(baseSummaryRequest.getEndTime(), paramMap, where,
                baseSummaryRequest.getTimeType());
        where = FilterBuildUtils.buildProjectNameFilter(baseSummaryRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        if (needFilterArea) {
            where = FilterBuildUtils.buildCountryFilter(new ArrayList<>(), paramMap, where);
            where = FilterBuildUtils.buildProvinceFilter(new ArrayList<>(), paramMap, where);
        }
        if (needFilterVisitorType) {
            where = FilterBuildUtils.buildVisitorTypeFilter("", paramMap, where);
        }
        return where;
    }
}
