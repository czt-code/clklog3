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

import java.io.IOException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import com.zcunsoft.clklog.api.entity.ck.ChannelNativeQuery;
import com.zcunsoft.clklog.api.models.ProjectStatDateCount;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.zcunsoft.clklog.api.cfg.ClklogApiSetting;
import com.zcunsoft.clklog.api.cfg.RedisConstsConfig;
import com.zcunsoft.clklog.api.constant.Constants;
import com.zcunsoft.clklog.api.entity.clickhouse.*;
import com.zcunsoft.clklog.api.handlers.ConstsDataHolder;
import com.zcunsoft.clklog.api.models.ProjectSetting;
import com.zcunsoft.clklog.api.models.TimeFrame;
import com.zcunsoft.clklog.api.models.area.*;
import com.zcunsoft.clklog.api.models.channel.*;
import com.zcunsoft.clklog.api.models.device.GetDeviceDetailPageRequest;
import com.zcunsoft.clklog.api.models.device.GetDeviceDetailPageResponse;
import com.zcunsoft.clklog.api.models.device.GetDeviceDetailPageResponseData;
import com.zcunsoft.clklog.api.models.enums.SortType;
import com.zcunsoft.clklog.api.models.enums.VisitorType;
import com.zcunsoft.clklog.api.models.eventanalysis.enums.DimensionType;
import com.zcunsoft.clklog.api.models.internalsearchword.GetInternalSearchWordDetailRequest;
import com.zcunsoft.clklog.api.models.internalsearchword.GetInternalSearchWordDetailResponse;
import com.zcunsoft.clklog.api.models.internalsearchword.GetInternalSearchWordDetailResponseData;
import com.zcunsoft.clklog.api.models.os.GetOsDetailRequest;
import com.zcunsoft.clklog.api.models.os.GetOsDetailResponse;
import com.zcunsoft.clklog.api.models.searchword.GetSearchWordDetailRequest;
import com.zcunsoft.clklog.api.models.searchword.GetSearchWordDetailResponse;
import com.zcunsoft.clklog.api.models.searchword.GetSearchWordDetailResponseData;
import com.zcunsoft.clklog.api.models.searchword.SearchWordDetail;
import com.zcunsoft.clklog.api.models.sourcewebsite.*;
import com.zcunsoft.clklog.api.models.summary.*;
import com.zcunsoft.clklog.api.models.trend.*;
import com.zcunsoft.clklog.api.models.uservisit.*;
import com.zcunsoft.clklog.api.models.visitor.*;
import com.zcunsoft.clklog.api.services.utils.FilterBuildUtils;
import com.zcunsoft.clklog.api.services.utils.TrendUtils;
import com.zcunsoft.clklog.api.utils.MathUtils;
import com.zcunsoft.clklog.api.utils.TimeUtils;
import com.zcunsoft.clklog.common.utils.ObjectMapperUtil;

/**
 * 统计服务.
 */
@Service
public class ReportServiceImpl implements IReportService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final NamedParameterJdbcTemplate clickHouseJdbcTemplate;

    private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    private final ThreadLocal<DateFormat> hFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("HH"));

    private final ThreadLocal<DateFormat> yMdHmsFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    private final ThreadLocal<DateFormat> yMdHFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH"));

    private final ClklogApiSetting clklogApiSetting;

    private final ConstsDataHolder constsDataHolder;

    private final ObjectMapperUtil objectMapper;

    private final StringRedisTemplate queueRedisTemplate;

    private final RedisConstsConfig redisConstsConfig;

    private final TypeReference<HashMap<String, ProjectSetting>> htProjectSettingTypeReference = new TypeReference<HashMap<String, ProjectSetting>>() {
    };

    @Value("#{T(com.zcunsoft.clklog.api.utils.ResourceReader).readFileToString('classpath:trend_prediction_for_in_dates.sql')}")
    private String trendPredictionForInDatesSql;

    private final ChannelNativeQuery channelNativeQuery;

    /**
     * Instantiates a new Report service.
     *
     * @param clickHouseJdbcTemplate the click house jdbc template
     * @param clklogApiSetting       the clklog api setting
     * @param constsDataHolder       the consts data holder
     * @param objectMapper           the object mapper
     * @param redisConstsConfig      the redis consts config
     * @param queueRedisTemplate     the queue redis template
     * @param channelNativeQuery     the channel native query
     */
    public ReportServiceImpl(NamedParameterJdbcTemplate clickHouseJdbcTemplate, ClklogApiSetting clklogApiSetting,
                             ConstsDataHolder constsDataHolder, ObjectMapperUtil objectMapper, RedisConstsConfig redisConstsConfig, StringRedisTemplate queueRedisTemplate,
                             ChannelNativeQuery channelNativeQuery) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.clklogApiSetting = clklogApiSetting;
        this.constsDataHolder = constsDataHolder;
        this.objectMapper = objectMapper;
        this.redisConstsConfig = redisConstsConfig;
        this.queueRedisTemplate = queueRedisTemplate;
        this.channelNativeQuery = channelNativeQuery;
    }

    private static final ThreadLocal<DecimalFormat> decimalFormat = ThreadLocal.withInitial(() -> new DecimalFormat("0.####"));

    @Override
    public GetFlowResponse getFlow(GetFlowRequest getFlowRequest) {
        GetFlowResponse response = new GetFlowResponse();
        try {
            GetFlowResponseData responseData = new GetFlowResponseData();
            responseData.setCurrent(getFlowByTimeframe(getFlowRequest));
            TimeFrame timeFrame = getPreviousTimeframe(getFlowRequest.getStartTime(), getFlowRequest.getTimeType());

            GetFlowRequest previousReq = new GetFlowRequest();
            BeanUtils.copyProperties(getFlowRequest, previousReq);
            previousReq.setStartTime(timeFrame.getStartTime());
            previousReq.setEndTime(timeFrame.getEndTime());
            responseData.setPrevious(getFlowByTimeframe(previousReq));

            TimeFrame samePeriodTimeframe = getSamePeriodTimeframe(getFlowRequest.getStartTime(),
                    getFlowRequest.getTimeType());
            if (samePeriodTimeframe != null) {
                GetFlowRequest sameReq = new GetFlowRequest();
                BeanUtils.copyProperties(getFlowRequest, sameReq);
                sameReq.setStartTime(samePeriodTimeframe.getStartTime());
                sameReq.setEndTime(samePeriodTimeframe.getEndTime());
                responseData.setSamePeriod(getFlowByTimeframe(sameReq));
            }
            responseData.setCurrentPrediction(getTodayFlowPrediction(responseData.getCurrent(), getFlowRequest));

            response.setData(responseData);
        } catch (Exception ex) {
            logger.error("getFlow error", ex);
            response.setCode(500);
            response.setMsg("操作失败");
        }
        return response;
    }

    @Override
    public GetFlowTrendResponse getFlowTrend(GetFlowTrendRequest getFlowTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        BaseSummaryRequest request = getFlowTrendRequest;
        String summaryWhere = buildSummaryWhere(request, paramMap);

        List<FlowDetail> flowDetailList = new ArrayList<>();
        if (DimensionType.day.getValue().equalsIgnoreCase(getFlowTrendRequest.getTimeType())) {
            flowDetailList = getFlowTrendByHour(paramMap, null, summaryWhere);
        } else {
            String getListSql = "select * from flow_trend_bydate t";

            if (StringUtils.isNotBlank(summaryWhere)) {
                getListSql += " where " + summaryWhere.substring(4);
            }
            getListSql += " order by t.stat_date";

            List<FlowTrendbydate> flowTrendbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                    new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));
            Timestamp startTime = FilterBuildUtils.transformFilterTime(getFlowTrendRequest.getStartTime(), true,
                    getFlowTrendRequest.getTimeType());
            Timestamp endTime = FilterBuildUtils.transformFilterTime(getFlowTrendRequest.getEndTime(), false,
                    getFlowTrendRequest.getTimeType());

            if (DimensionType.week.getValue().equalsIgnoreCase(getFlowTrendRequest.getTimeType())) {
                flowDetailList = getFlowTrendByDate(flowTrendbydateList, null, startTime, endTime);
            } else if (DimensionType.month.getValue().equalsIgnoreCase(getFlowTrendRequest.getTimeType())) {
                flowDetailList = getFlowTrendByDate(flowTrendbydateList, null, startTime, endTime);
            } else if ("year".equalsIgnoreCase(getFlowTrendRequest.getTimeType())) {
                flowDetailList = getFlowTrendByMonth(flowTrendbydateList, null, startTime, endTime);
            }
        }

        GetFlowTrendResponse responseData = new GetFlowTrendResponse();
        responseData.setData(flowDetailList);
        return responseData;
    }

    @Override
    public GetVisitorSummaryResponse getVisitor(GetVisitorSummaryRequest getVisitorRequest) {
        GetVisitorSummaryResponse response = new GetVisitorSummaryResponse();

        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select is_first_day,sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv, sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from visitor_detail_bydate t";

        BaseSummaryRequest request = getVisitorRequest;

        String summaryWhere = buildSummaryWhere(request, paramMap, false);

        if (StringUtils.isNotBlank(summaryWhere)) {
            getListSql += " where   " + summaryWhere.substring(4);
        }
        getListSql += " group by is_first_day";

        List<VisitorSummarybydate> visitorList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<VisitorSummarybydate>(VisitorSummarybydate.class));

        GetVisitorSummaryResponseData responseData = new GetVisitorSummaryResponseData();

        Optional<VisitorSummarybydate> optionalVisitorOld = visitorList.stream()
                .filter(f -> f.getIsFirstDay().equalsIgnoreCase("false")).findAny();
        if (optionalVisitorOld.isPresent()) {
            FlowSummary flowSummary = assemblyFlowSummary(optionalVisitorOld.get());
            responseData.setOldVisitor(flowSummary);

        }
        Optional<VisitorSummarybydate> optionalVisitorNew = visitorList.stream()
                .filter(f -> f.getIsFirstDay().equalsIgnoreCase("true")).findAny();
        if (optionalVisitorNew.isPresent()) {
            FlowSummary flowSummary = assemblyFlowSummary(optionalVisitorNew.get());
            responseData.setNewVisitor(flowSummary);

        }
        response.setData(responseData);
        return response;
    }

    @Override
    public GetSearchWordResponse getSearchWord(GetSearchWordRequest getSearchWordRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select searchword,sum(pv) as pv from searchword_detail_bydate t";

        BaseSummaryRequest request = getSearchWordRequest;

        String summaryWhere = buildSummaryWhere(request, paramMap);

        if (StringUtils.isNotBlank(summaryWhere)) {
            getListSql += " where " + summaryWhere.substring(4);
        }
        getListSql += " group by searchword order by pv desc limit 11";

        List<SearchwordSummarybydate> searchwordList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<SearchwordSummarybydate>(SearchwordSummarybydate.class));

        SearchwordSummarybydate totalSearchwordSummarybydate = null;
        Optional<SearchwordSummarybydate> optionalSearchwordSummarybydate = searchwordList.stream()
                .filter(f -> f.getSearchword().equalsIgnoreCase("all")).findAny();
        if (optionalSearchwordSummarybydate.isPresent()) {
            totalSearchwordSummarybydate = optionalSearchwordSummarybydate.get();
        }
        GetSearchWordResponse response = new GetSearchWordResponse();
        List<GetSearchWordResponseData> visitUriResponseDataList = new ArrayList<>();
        for (SearchwordSummarybydate searchwordSummarybydate : searchwordList) {
            if (!searchwordSummarybydate.getSearchword().equalsIgnoreCase("all")) {
                GetSearchWordResponseData getSearchWordResponseData = new GetSearchWordResponseData();
                getSearchWordResponseData.setWord(searchwordSummarybydate.getSearchword());
                getSearchWordResponseData.setPv(searchwordSummarybydate.getPv());
                getSearchWordResponseData.setPercent(0.0f);
                if (totalSearchwordSummarybydate != null && totalSearchwordSummarybydate.getPv() > 0) {
                    float pvRate = searchwordSummarybydate.getPv() * 1.0f / totalSearchwordSummarybydate.getPv();
                    getSearchWordResponseData.setPercent(Float.parseFloat(decimalFormat.get().format(pvRate)));
                }
                getSearchWordResponseData.setChannel(searchwordSummarybydate.getLib());
                visitUriResponseDataList.add(getSearchWordResponseData);
            }
        }
        response.setData(visitUriResponseDataList);
        return response;
    }

    @Override
    public GetSearchWordResponse getInternalSearchWordTop10(GetSearchWordRequest getSearchWordRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select searchword,sum(pv) as pv from internal_searchword_detail_bydate t";
        String getSummarySql = "select sum(pv) as pv from internal_searchword_detail_bydate t";
        BaseSummaryRequest request = getSearchWordRequest;

        String summaryWhere = buildInterSearchWordSummaryWhere(request, paramMap);

        if (StringUtils.isNotBlank(summaryWhere)) {
            getListSql += " where " + summaryWhere.substring(4);
            getSummarySql +=" where " + summaryWhere.substring(4);
        }
        getListSql += " group by searchword order by pv desc limit 10";

        List<InternalSearchwordDetailbydate> searchwordList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<InternalSearchwordDetailbydate>(InternalSearchwordDetailbydate.class));

        InternalSearchwordDetailbydate totalInternalSearchwordDetailbydate = null;
        List<InternalSearchwordDetailbydate> totalSearchwordList = clickHouseJdbcTemplate.query(getSummarySql, paramMap,
                new BeanPropertyRowMapper<InternalSearchwordDetailbydate>(InternalSearchwordDetailbydate.class));
        if (!totalSearchwordList.isEmpty()) {
            totalInternalSearchwordDetailbydate = totalSearchwordList.get(0);
        }
        GetSearchWordResponse response = new GetSearchWordResponse();
        List<GetSearchWordResponseData> visitUriResponseDataList = new ArrayList<>();
        for (InternalSearchwordDetailbydate internalSearchwordDetailbydate : searchwordList) {
            if (!internalSearchwordDetailbydate.getSearchword().equalsIgnoreCase("all")) {
                GetSearchWordResponseData getSearchWordResponseData = new GetSearchWordResponseData();
                getSearchWordResponseData.setWord(internalSearchwordDetailbydate.getSearchword());
                getSearchWordResponseData.setPv(internalSearchwordDetailbydate.getPv());
                getSearchWordResponseData.setPercent(0.0f);
                if (totalInternalSearchwordDetailbydate != null && totalInternalSearchwordDetailbydate.getPv() > 0) {
                    float pvRate = internalSearchwordDetailbydate.getPv() * 1.0f
                            / totalInternalSearchwordDetailbydate.getPv();
                    getSearchWordResponseData.setPercent(Float.parseFloat(decimalFormat.get().format(pvRate)));
                }
                getSearchWordResponseData.setChannel(internalSearchwordDetailbydate.getLib());
                visitUriResponseDataList.add(getSearchWordResponseData);
            }
        }
        response.setData(visitUriResponseDataList);
        return response;
    }

    @Override
    public GetAreaResponse getArea(GetAreaRequest getAreaRequest) {
        GetAreaDetailRequest getAreaDetailRequest = new GetAreaDetailRequest();
        BeanUtils.copyProperties(getAreaRequest, getAreaDetailRequest);

        return getAreaDetailTop10(getAreaDetailRequest);
    }

    @Override
    public GetAreaDetailPageResponse getAreaDetailList(GetAreaDetailPageRequest getAreaDetailPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from area_detail_bydate t";
        String getListSql = "select t.province as province," + selectSql;
        String getSummarySql = "select " + selectSql;
        String getCountSql = "select countDistinct(t.province)  from area_detail_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getAreaDetailPageRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getAreaDetailPageRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getAreaDetailPageRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getAreaDetailPageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getAreaDetailPageRequest.getVisitorType(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.province<>'all' and t.city<> 'all' and t.country='中国' and " + where;
            getSummarySql += " where t.province='all' and t.city='all' and t.country='中国' and " + where;
            getCountSql += " where t.province<>'all'and t.city<>'all' and t.country='中国' and " + where;
        }

        getListSql += " group by t.province ";
        String sortSql = SortType.getSortSql(SortType.AreaDetail, getAreaDetailPageRequest.getSortName(),
                getAreaDetailPageRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit " + (getAreaDetailPageRequest.getPageNum() - 1) * getAreaDetailPageRequest.getPageSize()
                + "," + getAreaDetailPageRequest.getPageSize();

        List<AreaDetailbydate> areaDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        List<AreaDetailbydate> summaryAreaDetailbydate = clickHouseJdbcTemplate.query(getSummarySql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);
        AreaDetailbydate totalAreaDetailbydate = null;
        if (summaryAreaDetailbydate.size() > 0) {
            totalAreaDetailbydate = summaryAreaDetailbydate.get(0);
        }

        List<AreaDetail> areaDetailList = new ArrayList<>();

        GetAreaDetailPageResponse response = new GetAreaDetailPageResponse();
        GetAreaDetailPageResponseData responseData = new GetAreaDetailPageResponseData();
        for (AreaDetailbydate areaDetailbydate : areaDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(areaDetailbydate, totalAreaDetailbydate);
            AreaDetail areaDetail = new AreaDetail();
            areaDetail.setAvgPv(flowDetail.getAvgPv());
            areaDetail.setAvgVisitTime((long)flowDetail.getAvgVisitTime());
            areaDetail.setNewUvRate(flowDetail.getNewUvRate());
            areaDetail.setBounceRate(flowDetail.getBounceRate());
            areaDetail.setIpCount(flowDetail.getIpCount());
            areaDetail.setNewUv(flowDetail.getNewUv());
//            areaDetail.setCountry(areaDetailbydate.getCountry());
            areaDetail.setProvince(
                    StringUtils.equalsIgnoreCase("未知省份", areaDetailbydate.getProvince()) ? Constants.DEFAULT_PROVICE
                            : areaDetailbydate.getProvince());
            areaDetail.setPv(flowDetail.getPv());
            areaDetail.setPvRate(flowDetail.getPvRate());
            areaDetail.setUv(flowDetail.getUv());
            areaDetail.setUvRate(flowDetail.getUvRate());
            areaDetail.setVisitCount(flowDetail.getVisitCount());
            areaDetail.setIpCountRate(flowDetail.getIpCountRate());
            areaDetail.setVisitCountRate(flowDetail.getVisitCountRate());
            areaDetail.setVisitTimeRate(flowDetail.getVisitTimeRate());
            areaDetailList.add(areaDetail);
        }
        responseData.setRows(areaDetailList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetAreaDetailCityResponse getAreaDetailCityList(GetAreaDetailCityRequest getAreaDetailCityRequest) {
        GetAreaDetailCityResponse response = new GetAreaDetailCityResponse();
        if (StringUtils.isBlank(getAreaDetailCityRequest.getProvince())) {
            return response;
        }
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from area_detail_bydate t";
        String getListSql = "select t.city as city," + selectSql;
        String getSummarySql = "select " + selectSql;
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getAreaDetailCityRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getAreaDetailCityRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getAreaDetailCityRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getAreaDetailCityRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getAreaDetailCityRequest.getVisitorType(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.province=:province and t.city<> 'all' and t.country='中国' and " + where;
            getSummarySql += " where t.province=:province and t.city='all' and t.country='中国' and " + where;
            paramMap.addValue("province", getAreaDetailCityRequest.getProvince());
        }

        getListSql += " group by t.city ";
        String sortSql = SortType.getSortSql(SortType.AreaDetail, getAreaDetailCityRequest.getSortName(),
                getAreaDetailCityRequest.getSortOrder());
        getListSql += sortSql;

        List<AreaDetailbydate> areaDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        List<AreaDetailbydate> summaryAreaDetailbydate = clickHouseJdbcTemplate.query(getSummarySql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        AreaDetailbydate totalAreaDetailbydate = null;
        if (summaryAreaDetailbydate.size() > 0) {
            totalAreaDetailbydate = summaryAreaDetailbydate.get(0);
        }
        List<AreaDetail> areaDetailList = new ArrayList<>();
        for (AreaDetailbydate areaDetailbydate : areaDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(areaDetailbydate, totalAreaDetailbydate);
            AreaDetail areaDetail = new AreaDetail();
            areaDetail.setAvgPv(flowDetail.getAvgPv());
            areaDetail.setAvgVisitTime((long) flowDetail.getAvgVisitTime());
            areaDetail.setNewUvRate(flowDetail.getNewUvRate());
            areaDetail.setBounceRate(flowDetail.getBounceRate());
            areaDetail.setIpCount(flowDetail.getIpCount());
            areaDetail.setNewUv(flowDetail.getNewUv());

            areaDetail.setProvince(
                    StringUtils.equalsIgnoreCase("未知省份", areaDetailbydate.getProvince()) ? Constants.DEFAULT_PROVICE
                            : areaDetailbydate.getProvince());
            areaDetail.setPv(flowDetail.getPv());
            areaDetail.setPvRate(flowDetail.getPvRate());
            areaDetail.setUv(flowDetail.getUv());
            areaDetail.setUvRate(flowDetail.getUvRate());
            areaDetail.setVisitCount(flowDetail.getVisitCount());
            areaDetail.setCity(areaDetailbydate.getCity());
            areaDetail.setIpCountRate(flowDetail.getIpCountRate());
            areaDetail.setVisitCountRate(flowDetail.getVisitCountRate());
            areaDetail.setVisitTimeRate(flowDetail.getVisitTimeRate());
            areaDetailList.add(areaDetail);
        }
        response.setData(areaDetailList);
        return response;
    }

    @Override
    public GetAreaDetailPageResponse getCountryDetailList(GetAreaDetailPageRequest getAreaDetailPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from area_detail_bydate t";
        String getListSql = "select t.country as country," + selectSql;
        String getSummarySql = "select " + selectSql;
        String getCountSql = "select countDistinct(country) from area_detail_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getAreaDetailPageRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getAreaDetailPageRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getAreaDetailPageRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getAreaDetailPageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getAreaDetailPageRequest.getVisitorType(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.country<>'all' and t.province<>'all' and t.city<>'all' and " + where;
            getSummarySql += " where t.country='all' and t.province='all' and t.city='all' and " + where;
            getCountSql += " where t.country<>'all' and t.province<>'all' and t.city<>'all' and " + where;
        }

        getListSql += " group by t.country ";
        String sortSql = SortType.getSortSql(SortType.AreaDetail, getAreaDetailPageRequest.getSortName(),
                getAreaDetailPageRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit " + (getAreaDetailPageRequest.getPageNum() - 1) * getAreaDetailPageRequest.getPageSize()
                + "," + getAreaDetailPageRequest.getPageSize();

        List<AreaDetailbydate> areaDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        List<AreaDetailbydate> summaryAreaDetailbydate = clickHouseJdbcTemplate.query(getSummarySql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);
        AreaDetailbydate totalAreaDetailbydate = null;
        if (summaryAreaDetailbydate.size() > 0) {
            totalAreaDetailbydate = summaryAreaDetailbydate.get(0);
        }

        List<AreaDetail> areaDetailList = new ArrayList<>();

        GetAreaDetailPageResponse response = new GetAreaDetailPageResponse();
        GetAreaDetailPageResponseData responseData = new GetAreaDetailPageResponseData();
        for (AreaDetailbydate areaDetailbydate : areaDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(areaDetailbydate, totalAreaDetailbydate);
            AreaDetail areaDetail = new AreaDetail();
            areaDetail.setAvgPv(flowDetail.getAvgPv());
            areaDetail.setAvgVisitTime((long) flowDetail.getAvgVisitTime());
            areaDetail.setNewUvRate(flowDetail.getNewUvRate());
            areaDetail.setBounceRate(flowDetail.getBounceRate());
            areaDetail.setIpCount(flowDetail.getIpCount());
            areaDetail.setNewUv(flowDetail.getNewUv());
            areaDetail.setCountry(areaDetailbydate.getCountry());
            areaDetail.setPv(flowDetail.getPv());
            areaDetail.setPvRate(flowDetail.getPvRate());
            areaDetail.setUv(flowDetail.getUv());
            areaDetail.setUvRate(flowDetail.getUvRate());
            areaDetail.setVisitCount(flowDetail.getVisitCount());
            areaDetail.setIpCountRate(flowDetail.getIpCountRate());
            areaDetail.setVisitCountRate(flowDetail.getVisitCountRate());
            areaDetail.setVisitTimeRate(flowDetail.getVisitTimeRate());
            areaDetailList.add(areaDetail);
        }
        responseData.setRows(areaDetailList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    private AreaDetailbydate getAreaSummarybydate(GetAreaDetailComparePageRequest getAreaDetailComparePageRequest,
                                                  Timestamp startTime, Timestamp endTime, String type) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from area_detail_bydate t";
        String getSummarySql = "select " + selectSql;
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getAreaDetailComparePageRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getAreaDetailComparePageRequest.getStartTime(), paramMap,
                where);
        where = FilterBuildUtils.buildStatDateEndFilter(getAreaDetailComparePageRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getAreaDetailComparePageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getAreaDetailComparePageRequest.getVisitorType(), paramMap,
                where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            if ("country".equals(type)) {
                getSummarySql += " where t.province='all' and t.country='all' and " + where;
            } else {
                getSummarySql += " where t.province='all' and t.country='中国' and " + where;
            }
        }

        List<AreaDetailbydate> summaryAreaDetailbydate = clickHouseJdbcTemplate.query(getSummarySql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        AreaDetailbydate totalAreaDetailbydate = null;
        if (summaryAreaDetailbydate.size() > 0) {
            totalAreaDetailbydate = summaryAreaDetailbydate.get(0);
        }
        return totalAreaDetailbydate;
    }

    @Override
    public GetAreaDetailComparePageResponse getProvinceDetailListByCompare(
            GetAreaDetailComparePageRequest getAreaDetailComparePageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getAllSql = "select p1.*,p2.* from ";
        String getAllCountSql = "select countDistinct(p3.province,p3.compare_province) from ";
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from area_detail_bydate t";
        String compareSelectSql = "sum(pv) as compare_pv,sum(ip_count) as compare_ip_count,sum(visit_count) as compare_visit_count,sum(uv) as compare_uv,sum(new_uv) as compare_new_uv,sum(visit_time) as compare_visit_time,sum(bounce_count) as compare_bounce_count from area_detail_bydate t";
        String getListSql = "select t.province as province," + selectSql;
        String getCompareListSql = "select t.province as compare_province," + compareSelectSql;
        String selectListWhere = "";

        selectListWhere = FilterBuildUtils.buildChannelFilter(getAreaDetailComparePageRequest.getChannel(), paramMap,
                selectListWhere);
        selectListWhere = FilterBuildUtils.buildStatDateStartFilter(getAreaDetailComparePageRequest.getStartTime(),
                paramMap, selectListWhere);
        selectListWhere = FilterBuildUtils.buildStatDateEndFilter(getAreaDetailComparePageRequest.getEndTime(),
                paramMap, selectListWhere);
        selectListWhere = FilterBuildUtils.buildProjectNameFilter(getAreaDetailComparePageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, selectListWhere);
        selectListWhere = FilterBuildUtils.buildVisitorTypeFilter(getAreaDetailComparePageRequest.getVisitorType(),
                paramMap, selectListWhere);

        String compareSelectListWhere = "";

        compareSelectListWhere = FilterBuildUtils.buildChannelFilter(getAreaDetailComparePageRequest.getChannel(),
                paramMap, compareSelectListWhere);
        compareSelectListWhere = FilterBuildUtils.buildCompareStatDateStartFilter(
                getAreaDetailComparePageRequest.getCompareStartTime(), paramMap, compareSelectListWhere);
        compareSelectListWhere = FilterBuildUtils.buildCompareStatDateEndFilter(
                getAreaDetailComparePageRequest.getCompareEndTime(), paramMap, compareSelectListWhere);
        compareSelectListWhere = FilterBuildUtils.buildProjectNameFilter(
                getAreaDetailComparePageRequest.getProjectName(), clklogApiSetting.getProjectName(), paramMap,
                compareSelectListWhere);
        compareSelectListWhere = FilterBuildUtils.buildVisitorTypeFilter(
                getAreaDetailComparePageRequest.getVisitorType(), paramMap, compareSelectListWhere);

        if (StringUtils.isNotBlank(selectListWhere)) {
            selectListWhere = selectListWhere.substring(4);
            compareSelectListWhere = compareSelectListWhere.substring(4);
            getListSql += " where t.province <> 'all' and t.city <> 'all' and t.country='中国' and " + selectListWhere;
            getCompareListSql += " where t.province <> 'all' and t.city <> 'all' and t.country='中国' and "
                    + compareSelectListWhere;
        }

        getListSql += " group by t.province ";
        getCompareListSql += " group by t.province ";
        getAllSql += "(" + getListSql + ") p1 full outer join (" + getCompareListSql
                + ") p2 on p1.province=p2.compare_province";

        getAllCountSql += "(" + getAllSql + ") p3";
        getAllSql += " limit "
                + (getAreaDetailComparePageRequest.getPageNum() - 1) * getAreaDetailComparePageRequest.getPageSize()
                + "," + getAreaDetailComparePageRequest.getPageSize();
        List<AreaDetailbycompare> areaDetailbydateList = clickHouseJdbcTemplate.query(getAllSql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbycompare>(AreaDetailbycompare.class));
        Long total = clickHouseJdbcTemplate.queryForObject(getAllCountSql, paramMap, Long.class);

        AreaDetailbydate totalCompareAreaDetailbydate1 = getAreaSummarybydate(getAreaDetailComparePageRequest,
                getAreaDetailComparePageRequest.getStartTime(), getAreaDetailComparePageRequest.getEndTime(),
                "province");
        AreaDetailbydate totalCompareAreaDetailbydate2 = getAreaSummarybydate(getAreaDetailComparePageRequest,
                getAreaDetailComparePageRequest.getCompareStartTime(),
                getAreaDetailComparePageRequest.getCompareEndTime(), "province");

        GetAreaDetailComparePageResponseData responseData = new GetAreaDetailComparePageResponseData();
        responseData.setTotal(total);
        List<AreaDetailCompare> rows = new ArrayList<AreaDetailCompare>();
        for (AreaDetailbycompare areaDetailbydate : areaDetailbydateList) {
            AreaDetailCompare areaDetailCompare = new AreaDetailCompare();
            if (StringUtils.isEmpty(areaDetailbydate.getProvince())) {
                areaDetailCompare
                        .setProvince(StringUtils.equalsIgnoreCase("未知省份", areaDetailbydate.getCompareProvince())
                                ? Constants.DEFAULT_PROVICE
                                : areaDetailbydate.getCompareProvince());
            } else {
                areaDetailCompare.setProvince(
                        StringUtils.equalsIgnoreCase("未知省份", areaDetailbydate.getProvince()) ? Constants.DEFAULT_PROVICE
                                : areaDetailbydate.getProvince());
            }
            areaDetailCompare.setCountry(
                    StringUtils.isEmpty(areaDetailbydate.getCountry()) ? areaDetailbydate.getCompareCountry()
                            : areaDetailbydate.getCountry());
            List<AreaDetail> areaDetailList = new ArrayList<AreaDetail>();

            AreaDetailbydate areaDetailbydate1 = new AreaDetailbydate();
            areaDetailbydate1.setBounceCount(areaDetailbydate.getBounceCount());
            areaDetailbydate1.setIpCount(areaDetailbydate.getIpCount());
            areaDetailbydate1.setNewUv(areaDetailbydate.getNewUv());
            areaDetailbydate1.setUv(areaDetailbydate.getUv());
            areaDetailbydate1.setPv(areaDetailbydate.getPv());
            areaDetailbydate1.setVisitCount(areaDetailbydate.getVisitCount());
            areaDetailbydate1.setVisitTime(areaDetailbydate.getVisitTime());

            FlowDetail flowDetail1 = assemblyFlowDetail(areaDetailbydate1, totalCompareAreaDetailbydate1);
            // 拆分对比数据
            AreaDetail compare1 = new AreaDetail();
            compare1.setAvgPv(flowDetail1.getAvgPv());
            compare1.setAvgVisitTime((long) flowDetail1.getAvgVisitTime());
            compare1.setNewUvRate(flowDetail1.getNewUvRate());
            compare1.setBounceRate(flowDetail1.getBounceRate());
            compare1.setIpCount(flowDetail1.getIpCount());
            compare1.setNewUv(flowDetail1.getNewUv());
            compare1.setPv(flowDetail1.getPv());
            compare1.setPvRate(flowDetail1.getPvRate());
            compare1.setUv(flowDetail1.getUv());
            compare1.setUvRate(flowDetail1.getUvRate());
            compare1.setVisitCount(flowDetail1.getVisitCount());

            AreaDetailbydate areaDetailbydate2 = new AreaDetailbydate();
            areaDetailbydate2.setBounceCount(areaDetailbydate.getCompareBounceCount());
            areaDetailbydate2.setIpCount(areaDetailbydate.getCompareIpCount());
            areaDetailbydate2.setNewUv(areaDetailbydate.getCompareNewUv());
            areaDetailbydate2.setUv(areaDetailbydate.getCompareUv());
            areaDetailbydate2.setPv(areaDetailbydate.getComparePv());
            areaDetailbydate2.setVisitCount(areaDetailbydate.getCompareVisitCount());
            areaDetailbydate2.setVisitTime(areaDetailbydate.getCompareVisitTime());

            FlowDetail flowDetail2 = assemblyFlowDetail(areaDetailbydate2, totalCompareAreaDetailbydate2);

            AreaDetail compare2 = new AreaDetail();
            compare2.setAvgPv(flowDetail2.getAvgPv());
            compare2.setAvgVisitTime((long) flowDetail2.getAvgVisitTime());
            compare2.setNewUvRate(flowDetail2.getNewUvRate());
            compare2.setBounceRate(flowDetail2.getBounceRate());
            compare2.setIpCount(areaDetailbydate.getCompareIpCount());
            compare2.setNewUv(areaDetailbydate.getCompareNewUv());
            compare2.setPv(areaDetailbydate.getComparePv());
            compare2.setPvRate(flowDetail2.getPvRate());
            compare2.setUv(areaDetailbydate.getCompareUv());
            compare2.setUvRate(flowDetail2.getUvRate());
            compare2.setVisitCount(areaDetailbydate.getCompareVisitCount());
            areaDetailList.add(compare1);
            areaDetailList.add(compare2);
            areaDetailCompare.setRows(areaDetailList);
            rows.add(areaDetailCompare);
        }
        responseData.setRows(rows);
        GetAreaDetailComparePageResponse response = new GetAreaDetailComparePageResponse();
        response.setData(responseData);
        return response;
    }

    @Override
    public GetAreaDetailComparePageResponse getCountryDetailListByCompare(
            GetAreaDetailComparePageRequest getAreaDetailComparePageRequest) {

        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getAllSql = "select p1.*,p2.* from ";
        String getAllCountSql = "select countDistinct(p3.country,p3.compare_country) from ";
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from area_detail_bydate t";
        String compareSelectSql = "sum(pv) as compare_pv,sum(ip_count) as compare_ip_count,sum(visit_count) as compare_visit_count,sum(uv) as compare_uv,sum(new_uv) as compare_new_uv,sum(visit_time) as compare_visit_time,sum(bounce_count) as compare_bounce_count from area_detail_bydate t";
        String getListSql = "select t.country as country," + selectSql;
        String getCompareListSql = "select t.country as compare_country," + compareSelectSql;
        String selectListWhere = "";

        selectListWhere = FilterBuildUtils.buildChannelFilter(getAreaDetailComparePageRequest.getChannel(), paramMap,
                selectListWhere);
        selectListWhere = FilterBuildUtils.buildStatDateStartFilter(getAreaDetailComparePageRequest.getStartTime(),
                paramMap, selectListWhere);
        selectListWhere = FilterBuildUtils.buildStatDateEndFilter(getAreaDetailComparePageRequest.getEndTime(),
                paramMap, selectListWhere);
        selectListWhere = FilterBuildUtils.buildProjectNameFilter(getAreaDetailComparePageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, selectListWhere);
        selectListWhere = FilterBuildUtils.buildVisitorTypeFilter(getAreaDetailComparePageRequest.getVisitorType(),
                paramMap, selectListWhere);

        String compareSelectListWhere = "";

        compareSelectListWhere = FilterBuildUtils.buildChannelFilter(getAreaDetailComparePageRequest.getChannel(),
                paramMap, compareSelectListWhere);
        compareSelectListWhere = FilterBuildUtils.buildCompareStatDateStartFilter(
                getAreaDetailComparePageRequest.getCompareStartTime(), paramMap, compareSelectListWhere);
        compareSelectListWhere = FilterBuildUtils.buildCompareStatDateEndFilter(
                getAreaDetailComparePageRequest.getCompareEndTime(), paramMap, compareSelectListWhere);
        compareSelectListWhere = FilterBuildUtils.buildProjectNameFilter(
                getAreaDetailComparePageRequest.getProjectName(), clklogApiSetting.getProjectName(), paramMap,
                compareSelectListWhere);
        compareSelectListWhere = FilterBuildUtils.buildVisitorTypeFilter(
                getAreaDetailComparePageRequest.getVisitorType(), paramMap, compareSelectListWhere);

        if (StringUtils.isNotBlank(selectListWhere)) {
            selectListWhere = selectListWhere.substring(4);
            compareSelectListWhere = compareSelectListWhere.substring(4);
            getListSql += " where t.province <> 'all' and t.country<>'all' and t.city<>'all' and " + selectListWhere;
            getCompareListSql += " where t.province <> 'all' and t.country<>'all' and t.city<>'all' and "
                    + compareSelectListWhere;
        }

        getListSql += " group by t.country ";
        getCompareListSql += " group by t.country ";
        getAllSql += "(" + getListSql + ") p1 full outer join (" + getCompareListSql
                + ") p2 on p1.country=p2.compare_country";

        getAllCountSql += "(" + getAllSql + ") p3";
        getAllSql += " limit "
                + (getAreaDetailComparePageRequest.getPageNum() - 1) * getAreaDetailComparePageRequest.getPageSize()
                + "," + getAreaDetailComparePageRequest.getPageSize();
        List<AreaDetailbycompare> areaDetailbydateList = clickHouseJdbcTemplate.query(getAllSql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbycompare>(AreaDetailbycompare.class));
        Long total = clickHouseJdbcTemplate.queryForObject(getAllCountSql, paramMap, Long.class);

        AreaDetailbydate totalCompareAreaDetailbydate1 = getAreaSummarybydate(getAreaDetailComparePageRequest,
                getAreaDetailComparePageRequest.getStartTime(), getAreaDetailComparePageRequest.getEndTime(),
                "country");
        AreaDetailbydate totalCompareAreaDetailbydate2 = getAreaSummarybydate(getAreaDetailComparePageRequest,
                getAreaDetailComparePageRequest.getCompareStartTime(),
                getAreaDetailComparePageRequest.getCompareEndTime(), "country");

        GetAreaDetailComparePageResponseData responseData = new GetAreaDetailComparePageResponseData();
        responseData.setTotal(total);
        List<AreaDetailCompare> rows = new ArrayList<AreaDetailCompare>();
        for (AreaDetailbycompare areaDetailbydate : areaDetailbydateList) {
            AreaDetailCompare areaDetailCompare = new AreaDetailCompare();
            areaDetailCompare.setCountry(
                    StringUtils.isEmpty(areaDetailbydate.getCountry()) ? areaDetailbydate.getCompareCountry()
                            : areaDetailbydate.getCountry());
            List<AreaDetail> areaDetailList = new ArrayList<AreaDetail>();

            AreaDetailbydate areaDetailbydate1 = new AreaDetailbydate();
            areaDetailbydate1.setBounceCount(areaDetailbydate.getBounceCount());
            areaDetailbydate1.setIpCount(areaDetailbydate.getIpCount());
            areaDetailbydate1.setNewUv(areaDetailbydate.getNewUv());
            areaDetailbydate1.setUv(areaDetailbydate.getUv());
            areaDetailbydate1.setPv(areaDetailbydate.getPv());
            areaDetailbydate1.setVisitCount(areaDetailbydate.getVisitCount());
            areaDetailbydate1.setVisitTime(areaDetailbydate.getVisitTime());

            FlowDetail flowDetail1 = assemblyFlowDetail(areaDetailbydate1, totalCompareAreaDetailbydate1);
            // 拆分对比数据
            AreaDetail compare1 = new AreaDetail();
            compare1.setAvgPv(flowDetail1.getAvgPv());
            compare1.setAvgVisitTime((long) flowDetail1.getAvgVisitTime());
            compare1.setNewUvRate(flowDetail1.getNewUvRate());
            compare1.setBounceRate(flowDetail1.getBounceRate());
            compare1.setIpCount(flowDetail1.getIpCount());
            compare1.setNewUv(flowDetail1.getNewUv());
            compare1.setPv(flowDetail1.getPv());
            compare1.setPvRate(flowDetail1.getPvRate());
            compare1.setUv(flowDetail1.getUv());
            compare1.setUvRate(flowDetail1.getUvRate());
            compare1.setVisitCount(flowDetail1.getVisitCount());

            AreaDetailbydate areaDetailbydate2 = new AreaDetailbydate();
            areaDetailbydate2.setBounceCount(areaDetailbydate.getCompareBounceCount());
            areaDetailbydate2.setIpCount(areaDetailbydate.getCompareIpCount());
            areaDetailbydate2.setNewUv(areaDetailbydate.getCompareNewUv());
            areaDetailbydate2.setUv(areaDetailbydate.getCompareUv());
            areaDetailbydate2.setPv(areaDetailbydate.getComparePv());
            areaDetailbydate2.setVisitCount(areaDetailbydate.getCompareVisitCount());
            areaDetailbydate2.setVisitTime(areaDetailbydate.getCompareVisitTime());

            FlowDetail flowDetail2 = assemblyFlowDetail(areaDetailbydate2, totalCompareAreaDetailbydate2);

            AreaDetail compare2 = new AreaDetail();
            compare2.setAvgPv(flowDetail2.getAvgPv());
            compare2.setAvgVisitTime((long) flowDetail2.getAvgVisitTime());
            compare2.setNewUvRate(flowDetail2.getNewUvRate());
            compare2.setBounceRate(flowDetail2.getBounceRate());
            compare2.setIpCount(areaDetailbydate.getCompareIpCount());
            compare2.setNewUv(areaDetailbydate.getCompareNewUv());
            compare2.setPv(areaDetailbydate.getComparePv());
            compare2.setPvRate(flowDetail2.getPvRate());
            compare2.setUv(areaDetailbydate.getCompareUv());
            compare2.setUvRate(flowDetail2.getUvRate());
            compare2.setVisitCount(areaDetailbydate.getCompareVisitCount());
            areaDetailList.add(compare1);
            areaDetailList.add(compare2);
            areaDetailCompare.setRows(areaDetailList);
            rows.add(areaDetailCompare);
        }
        responseData.setRows(rows);
        GetAreaDetailComparePageResponse response = new GetAreaDetailComparePageResponse();
        response.setData(responseData);
        return response;
    }

    @Override
    public GetAreaDetailTotalResponse getAreaDetailTotal(GetAreaDetailRequest getAreaDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from area_detail_bydate t";
        String getSummarySql = "select " + selectSql;
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getAreaDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getAreaDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getAreaDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getAreaDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getAreaDetailRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getAreaDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getAreaDetailRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getSummarySql += " where t.city='all' and " + where;
        }
        List<AreaDetailbydate> summaryAreaDetailbydate = clickHouseJdbcTemplate.query(getSummarySql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        AreaDetailbydate totalAreaDetailbydate = null;
        if (summaryAreaDetailbydate.size() > 0) {
            totalAreaDetailbydate = summaryAreaDetailbydate.get(0);
        }
        GetAreaDetailTotalResponse response = new GetAreaDetailTotalResponse();
        response.setData(assemblyFlowDetail(totalAreaDetailbydate, totalAreaDetailbydate));
        return response;
    }

    @Override
    public GetAreaResponse getAreaDetailTop10(GetAreaDetailRequest getAreaDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from area_detail_bydate t";
        String getListSql = "select t.province as province,t.country as country," + selectSql;
        String getSummarySql = "select " + selectSql;
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getAreaDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getAreaDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getAreaDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getAreaDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getAreaDetailRequest.getVisitorType(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.province<>'all' and t.country<>'all' and t.city<>'all' and " + where;
            getSummarySql += " where t.province='all' and t.country='all' and city='all' and " + where;

        }
        getListSql += " group by t.province,t.country order by visit_count desc";

        List<AreaDetailbydate> areaDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        List<AreaDetailbydate> summaryAreaDetailbydate = clickHouseJdbcTemplate.query(getSummarySql, paramMap,
                new BeanPropertyRowMapper<AreaDetailbydate>(AreaDetailbydate.class));

        AreaDetailbydate totalAreaDetailbydate = null;
        if (summaryAreaDetailbydate.size() > 0) {
            totalAreaDetailbydate = summaryAreaDetailbydate.get(0);
        }

        List<GetAreaResponseData> areaDetailList = new ArrayList<>();

        GetAreaResponse response = new GetAreaResponse();
        for (AreaDetailbydate areaDetailbydate : areaDetailbydateList) {

            FlowDetail flowDetail = assemblyFlowDetail(areaDetailbydate, totalAreaDetailbydate);
            GetAreaResponseData areaDetailTop = new GetAreaResponseData();
            areaDetailTop.setCountry(areaDetailbydate.getCountry());
            areaDetailTop.setProvince(areaDetailbydate.getProvince());
            areaDetailTop.setVisitCount(areaDetailbydate.getVisitCount());
            areaDetailTop.setVisitCountRate(flowDetail.getVisitCountRate());
            areaDetailTop.setPv(flowDetail.getPv());
            areaDetailTop.setPvRate(flowDetail.getPvRate());
            areaDetailTop.setUv(flowDetail.getUv());
            areaDetailTop.setUvRate(flowDetail.getUvRate());
            areaDetailList.add(areaDetailTop);

        }

        response.setData(areaDetailList);
        return response;
    }

    @Override
    public GetFlowTotalResponse getFlowTotal(GetFlowTrendTotalRequest getFlowTrendTotalRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select min(stat_date) as stat_date,sum(pv) as pv ,sum(visit_count) as visit_count,sum(uv) as uv ,sum(new_uv) as new_uv,sum(ip_count) as ip_count,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from flow_trend_bydate t";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getFlowTrendTotalRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getFlowTrendTotalRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getFlowTrendTotalRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getFlowTrendTotalRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getFlowTrendTotalRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getFlowTrendTotalRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getFlowTrendTotalRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }

        List<FlowTrendbydate> flowTrendbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));

        GetFlowTotalResponse response = new GetFlowTotalResponse();
        FlowTrendbydate flowTrendbydate = flowTrendbydateList.get(0);
        FlowDetail totalFlowDetail = new FlowDetail();
        totalFlowDetail.setAvgPv(0);
        totalFlowDetail.setAvgVisitTime(0);
        totalFlowDetail.setBounceRate(0);
        totalFlowDetail.setStatTime(yMdFORMAT.get().format(flowTrendbydate.getStatDate()));
        totalFlowDetail.setPv(flowTrendbydate.getPv());
        totalFlowDetail.setIpCount(flowTrendbydate.getIpCount());
        totalFlowDetail.setVisitCount(flowTrendbydate.getVisitCount());
        totalFlowDetail.setUv(flowTrendbydate.getUv());
        totalFlowDetail.setNewUv(flowTrendbydate.getNewUv());
        totalFlowDetail.setVisitTime(flowTrendbydate.getVisitTime());
        totalFlowDetail.setChannel(getLibTypeName("all"));

        if (totalFlowDetail.getVisitCount() > 0) {
            float avgPv = totalFlowDetail.getPv() * 1.0f / totalFlowDetail.getVisitCount();
            totalFlowDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

            float avgVisitTime = flowTrendbydate.getVisitTime() * 1.0f / totalFlowDetail.getVisitCount();
            totalFlowDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

            float bounceRate = flowTrendbydate.getBounceCount() * 1.0f / totalFlowDetail.getVisitCount();
            totalFlowDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
        }
        response.setData(totalFlowDetail);
        return response;
    }

    @Override
    public GetFlowDetailResponse getFlowDetail(GetFlowTrendDetailRequest getFlowTrendDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select * from flow_trend_bydate t";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getFlowTrendDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getFlowTrendDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getFlowTrendDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getFlowTrendDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getFlowTrendDetailRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getFlowTrendDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getFlowTrendDetailRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " order by t.stat_date";

        List<FlowTrendbydate> flowTrendbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));

        GetFlowDetailResponse response = new GetFlowDetailResponse();
        List<FlowDetail> flowDetailList = new ArrayList<>();

        FlowDetail totalFlowDetail = null;
        if (!flowTrendbydateList.isEmpty()) {
            totalFlowDetail = new FlowDetail();
            totalFlowDetail.setAvgPv(0);
            totalFlowDetail.setAvgVisitTime(0);
            totalFlowDetail.setBounceRate(0);
        }
        int totalVisitTime = 0;
        int totalBounceCount = 0;

        for (FlowTrendbydate flowTrendbydate : flowTrendbydateList) {
            // 合计
            totalFlowDetail.setPv(totalFlowDetail.getPv() + flowTrendbydate.getPv());
            totalFlowDetail.setIpCount(totalFlowDetail.getIpCount() + flowTrendbydate.getIpCount());
            totalFlowDetail.setVisitCount(totalFlowDetail.getVisitCount() + flowTrendbydate.getVisitCount());
            totalFlowDetail.setUv(totalFlowDetail.getUv() + flowTrendbydate.getUv());
            totalFlowDetail.setNewUv(totalFlowDetail.getNewUv() + flowTrendbydate.getNewUv());
            totalFlowDetail.setVisitTime(totalFlowDetail.getVisitTime() + flowTrendbydate.getVisitTime());
            totalFlowDetail.setChannel(getLibTypeName(flowTrendbydate.getLib()));
            totalVisitTime += flowTrendbydate.getVisitTime();
            totalBounceCount += flowTrendbydate.getBounceCount();
        }
        if (totalFlowDetail != null && totalFlowDetail.getVisitCount() > 0) {
            float avgPv = totalFlowDetail.getPv() * 1.0f / totalFlowDetail.getVisitCount();
            totalFlowDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

            float avgVisitTime = totalVisitTime * 1.0f / totalFlowDetail.getVisitCount();
            totalFlowDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

            float bounceRate = totalBounceCount * 1.0f / totalFlowDetail.getVisitCount();
            totalFlowDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
        }
        Timestamp startTime = FilterBuildUtils.transformFilterTime(getFlowTrendDetailRequest.getStartTime(), true,
                getFlowTrendDetailRequest.getTimeType());
        Timestamp endTime = FilterBuildUtils.transformFilterTime(getFlowTrendDetailRequest.getEndTime(), false,
                getFlowTrendDetailRequest.getTimeType());
        if (DimensionType.hour.getValue().equalsIgnoreCase(getFlowTrendDetailRequest.getTimeType())) {
            flowDetailList = getFlowTrendByHour(paramMap, totalFlowDetail, where);
        } else if (DimensionType.day.getValue().equalsIgnoreCase(getFlowTrendDetailRequest.getTimeType())) {
            flowDetailList = getFlowTrendByDate(flowTrendbydateList, totalFlowDetail, startTime, endTime);
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getFlowTrendDetailRequest.getTimeType())) {
            flowDetailList = getFlowTrendByWeek(flowTrendbydateList, totalFlowDetail, startTime, endTime);
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getFlowTrendDetailRequest.getTimeType())) {
            flowDetailList = getFlowTrendByMonth(flowTrendbydateList, totalFlowDetail, startTime, endTime);
        }
        response.setData(flowDetailList);
        return response;
    }

    @Override
    public GetFlowDetailResponse getFlowDetailByPreviousHour(GetFlowTrendDetailRequest getFlowTrendDetailRequest) {
        List<FlowDetail> nowDetailList = getFlowDetail(getFlowTrendDetailRequest).getData();
        Timestamp today = TimeUtils.getToday();
        String nowdate = this.yMdFORMAT.get().format(today);
        Timestamp yestdate = TimeUtils.getCurrentYesterday(today);
        getFlowTrendDetailRequest.setStartTime(yestdate);
        getFlowTrendDetailRequest.setEndTime(yestdate);
        List<FlowDetail> yestDayDetailList = getFlowDetail(getFlowTrendDetailRequest).getData();
        List<Calendar> previousHoursTimes = TimeUtils
                .getPreviousHoursTimes(getFlowTrendDetailRequest.getPreviousHour());
        List<FlowDetail> flowDetailList = new ArrayList<>();
        for (Calendar time : previousHoursTimes) {
            String ymdh = this.yMdHFORMAT.get().format(time.getTimeInMillis());
            Optional<FlowDetail> optionalNowDetail = nowDetailList.stream()
                    .filter(f -> (nowdate + " " + f.getStatTime()).equalsIgnoreCase(ymdh)).findAny();
            if (optionalNowDetail.isPresent()) {
                FlowDetail flowDetail = optionalNowDetail.get();
                flowDetail.setStatTime(nowdate + " " + flowDetail.getStatTime());
                flowDetailList.add(flowDetail);
            }
            Optional<FlowDetail> optionalYestDayDetail = yestDayDetailList.stream()
                    .filter(f -> (yestdate + " " + f.getStatTime()).equalsIgnoreCase(ymdh)).findAny();
            if (optionalYestDayDetail.isPresent()) {
                FlowDetail flowDetail = optionalYestDayDetail.get();
                flowDetail.setStatTime(yestdate + " " + flowDetail.getStatTime());
                flowDetailList.add(flowDetail);
            }
        }
        GetFlowDetailResponse response = new GetFlowDetailResponse();
        response.setData(flowDetailList);
        return response;
    }

    @Override
    public GetFlowTrendDetailCompareResponse getFlowDetailByCompare(
            GetFlowTrendDetailCompareRequest getFlowTrendDetailCompareRequest) {

        GetFlowTrendDetailRequest getFlowTrendDetailRequest1 = new GetFlowTrendDetailRequest();
        BeanUtils.copyProperties(getFlowTrendDetailCompareRequest, getFlowTrendDetailRequest1);
        getFlowTrendDetailRequest1.setTimeType("hour");
        List<FlowDetail> flowDetailList1 = getFlowDetail(getFlowTrendDetailRequest1).getData();

        GetFlowTrendDetailRequest getFlowTrendDetailRequest2 = new GetFlowTrendDetailRequest();
        BeanUtils.copyProperties(getFlowTrendDetailCompareRequest, getFlowTrendDetailRequest2);
        getFlowTrendDetailRequest2.setTimeType("hour");
        getFlowTrendDetailRequest2.setStartTime(getFlowTrendDetailCompareRequest.getCompareStartTime());
        getFlowTrendDetailRequest2.setEndTime(getFlowTrendDetailCompareRequest.getCompareEndTime());
        List<FlowDetail> flowDetailList2 = getFlowDetail(getFlowTrendDetailRequest2).getData();

        List<GetFlowTrendDetailCompareData> getFlowTrendDetailCompareDataList = new ArrayList<GetFlowTrendDetailCompareData>();

        for (FlowDetail flowDetail1 : flowDetailList1) {
            for (FlowDetail flowDetail2 : flowDetailList2) {
                if (flowDetail1.getStatTime().equals(flowDetail2.getStatTime())) {
                    GetFlowTrendDetailCompareData getFlowTrendDetailCompareData = new GetFlowTrendDetailCompareData();
                    getFlowTrendDetailCompareData.setStatTime(flowDetail1.getStatTime());
                    List<FlowDetail> flowDetailList3 = new ArrayList<FlowDetail>();
                    flowDetailList3.add(flowDetail1);
                    flowDetailList3.add(flowDetail2);
                    getFlowTrendDetailCompareData.setDetail(flowDetailList3);
                    getFlowTrendDetailCompareDataList.add(getFlowTrendDetailCompareData);
                }
            }
        }
        GetFlowTrendDetailCompareResponse response = new GetFlowTrendDetailCompareResponse();
        response.setData(getFlowTrendDetailCompareDataList);
        return response;
    }

    @Override
    public GetFlowTotalResponse getFlowPreviousMinTotal(GetFlowPreviousMinTotalRequest getFlowPreviousMinTotalRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getCountSql = "SELECT count(t1.pv) AS pv, COUNTDistinct(t1.user) AS uv,COUNTDistinct(t1.new_user) AS new_uv, COUNTDistinct(t1.client_ip) AS ipCount FROM (SELECT "
                + "multiIf(lib = 'js' AND event = '$pageview', event, lib IN ('iOS', 'Android') AND event = '$AppViewScreen', event, lib = 'MiniProgram' AND event = '$MPViewScreen', event, event = 'ClkViewScreen', event, NULL) AS pv,"
                + "multiIf(lib = 'js' AND event = '$pageview', user_id, lib IN ('iOS', 'Android') AND event = '$AppViewScreen', user_id, lib = 'MiniProgram' AND event = '$MPViewScreen', user_id, event = 'ClkViewScreen', user_id, NULL) AS user,"
                + "multiIf(lib = 'js' AND event = '$pageview' AND is_first_day = 'true', user_id, lib IN ('iOS', 'Android') AND event = '$AppViewScreen' AND is_first_day = 'true', user_id, lib = 'MiniProgram' AND event = '$MPViewScreen' AND is_first_day = 'true', user_id, event = 'ClkViewScreen' AND is_first_day = 'true', user_id, NULL) AS new_user, client_ip "
                + "FROM log_analysis t ";
        String where = "";
        where += " where t.log_time>=:logtime";
        paramMap.addValue("logtime", this.yMdHmsFORMAT.get()
                .format(TimeUtils.getCurrentPreviouseMinTime(getFlowPreviousMinTotalRequest.getPreviousMin())));
        where += " and t.stat_date>=:starttime";
        paramMap.addValue("starttime", this.yMdFORMAT.get().format(TimeUtils.getCurrentYesterday()));
        where = FilterBuildUtils.buildProjectNameFilter(getFlowPreviousMinTotalRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildChannelByAllFilter(getFlowPreviousMinTotalRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeByAllFilter(getFlowPreviousMinTotalRequest.getVisitorType(), paramMap,
                where);
        getCountSql += where;
        getCountSql += ") t1";

        FlowTrendbydate flowTrendbydate = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap,
                new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));
        GetFlowTotalResponse response = new GetFlowTotalResponse();

        FlowDetail totalFlowDetail = new FlowDetail();
        totalFlowDetail.setPv(flowTrendbydate.getPv());
        totalFlowDetail.setIpCount(flowTrendbydate.getIpCount());
        totalFlowDetail.setUv(flowTrendbydate.getUv());
        totalFlowDetail.setNewUv(flowTrendbydate.getNewUv());
        response.setData(totalFlowDetail);
        return response;
    }

    @Override
    public GetSearchWordDetailResponse getSearchWordDetail(GetSearchWordDetailRequest getSearchWordDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();

        String selectSql = " sum(pv) as pv,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(ip_count) as ip_count,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from searchword_detail_bydate t";
        String getListSql = "select searchword as searchword," + selectSql;
        String getSummarySql = "select " + selectSql;
        String getCountSql = "select  countDistinct(searchword) as searchword from searchword_detail_bydate t";

        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getSearchWordDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getSearchWordDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getSearchWordDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getSearchWordDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getSearchWordDetailRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getSearchWordDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getSearchWordDetailRequest.getProvince(), paramMap, where);
        if (StringUtils.isNotBlank(getSearchWordDetailRequest.getSearchword())) {
            where += " and t.searchword like :searchword";
            paramMap.addValue("searchword", "%" + getSearchWordDetailRequest.getSearchword() + "%");
        }
        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.searchword<>'all' and " + where;
            getSummarySql += " where t.searchword='all' and " + where;
            getCountSql += " where t.searchword<>'all' and " + where;
        }
        getListSql += " group by t.searchword ";
        String sortSql = SortType.getSortSql(SortType.SearchWordDetail, getSearchWordDetailRequest.getSortName(),
                getSearchWordDetailRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit "
                + (getSearchWordDetailRequest.getPageNum() - 1) * getSearchWordDetailRequest.getPageSize() + ","
                + getSearchWordDetailRequest.getPageSize();

        List<SearchWordDetail> searchWordDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<SearchWordDetail>(SearchWordDetail.class));

        List<SearchWordDetail> summarySearchWordDetailbydate = clickHouseJdbcTemplate.query(getSummarySql, paramMap,
                new BeanPropertyRowMapper<SearchWordDetail>(SearchWordDetail.class));

        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);
        SearchWordDetail totalSearchWordDetailbydate = null;
        if (summarySearchWordDetailbydate.size() > 0) {
            totalSearchWordDetailbydate = summarySearchWordDetailbydate.get(0);
        }

        List<FlowDetail> flowDetailList = new ArrayList<>();

        GetSearchWordDetailResponse response = new GetSearchWordDetailResponse();
        GetSearchWordDetailResponseData responseData = new GetSearchWordDetailResponseData();
        for (SearchWordDetail searchWordDetailbydate : searchWordDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(searchWordDetailbydate, totalSearchWordDetailbydate);
            flowDetail.setSearchword(searchWordDetailbydate.getSearchword());
            flowDetailList.add(flowDetail);
        }
        responseData.setRows(flowDetailList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetInternalSearchWordDetailResponse getInternalSearchWordDetail(
            GetInternalSearchWordDetailRequest getInternalSearchWordDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();

        String selectSql = " sum(pv) as pv,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(ip_count) as ip_count,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from internal_searchword_detail_bydate t";
        String getListSql = "select searchword as searchword," + selectSql;
        String getSummarySql = "select " + selectSql;
        String getCountSql = "select  countDistinct(searchword) as searchword from internal_searchword_detail_bydate t";

        String where = "";

        where = FilterBuildUtils.buildChannelByAllFilter(getInternalSearchWordDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getInternalSearchWordDetailRequest.getStartTime(), paramMap,
                where);
        where = FilterBuildUtils.buildStatDateEndFilter(getInternalSearchWordDetailRequest.getEndTime(), paramMap,
                where);
        where = FilterBuildUtils.buildProjectNameFilter(getInternalSearchWordDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeByAllFilter(getInternalSearchWordDetailRequest.getVisitorType(), paramMap,
                where);
        where = FilterBuildUtils.buildCountryByAllFilter(getInternalSearchWordDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByAllFilter(getInternalSearchWordDetailRequest.getProvince(), paramMap, where);
        if (StringUtils.isNotBlank(getInternalSearchWordDetailRequest.getSearchword())) {
            where += " and t.searchword like :searchword";
            paramMap.addValue("searchword", "%" + getInternalSearchWordDetailRequest.getSearchword() + "%");
        }
        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.searchword<>'all' and t.searchword<>'' and t.pv > 0 and " + where;
            getSummarySql += " where " + where;
            getCountSql += " where t.searchword<>'all' and t.searchword<>'' and t.pv > 0 and " + where;
        }
        getListSql += " group by t.searchword ";
        String sortSql = SortType.getSortSql(SortType.SearchWordDetail,
                getInternalSearchWordDetailRequest.getSortName(), getInternalSearchWordDetailRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit "
                + (getInternalSearchWordDetailRequest.getPageNum() - 1)
                * getInternalSearchWordDetailRequest.getPageSize()
                + "," + getInternalSearchWordDetailRequest.getPageSize();

        List<InternalSearchwordDetailbydate> internalSearchWordDetailbydateList = clickHouseJdbcTemplate.query(
                getListSql, paramMap,
                new BeanPropertyRowMapper<InternalSearchwordDetailbydate>(InternalSearchwordDetailbydate.class));

        List<InternalSearchwordDetailbydate> summaryInternalSearchWordDetailbydateList = clickHouseJdbcTemplate.query(
                getSummarySql, paramMap,
                new BeanPropertyRowMapper<InternalSearchwordDetailbydate>(InternalSearchwordDetailbydate.class));

        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);
        InternalSearchwordDetailbydate totalInternalSearchWordDetailbydate = null;
        if (summaryInternalSearchWordDetailbydateList.size() > 0) {
            totalInternalSearchWordDetailbydate = summaryInternalSearchWordDetailbydateList.get(0);
        }

        List<FlowDetail> flowDetailList = new ArrayList<>();

        GetInternalSearchWordDetailResponse response = new GetInternalSearchWordDetailResponse();
        GetInternalSearchWordDetailResponseData responseData = new GetInternalSearchWordDetailResponseData();
        for (InternalSearchwordDetailbydate internalSearchwordDetailbydate : internalSearchWordDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(internalSearchwordDetailbydate,
                    totalInternalSearchWordDetailbydate);
            flowDetail.setSearchword(internalSearchwordDetailbydate.getSearchword());
            flowDetailList.add(flowDetail);
        }
        responseData.setRows(flowDetailList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetChannelDetailResponse getChannelDetail(GetChannelDetailRequest getChannelDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select lib,sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from flow_trend_bydate t";
        String where = "";

        where = FilterBuildUtils.buildStatDateStartFilter(getChannelDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getChannelDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getChannelDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getChannelDetailRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getChannelDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getChannelDetailRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " group by t.lib";

        List<FlowTrendbydate> channelDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));

        List<FlowDetail> flowDetailList = new ArrayList<>();

        FlowTrendbydate totalChannelDetailbydate = null;

        Optional<FlowTrendbydate> optionalChannelDetailbydate = channelDetailbydateList.stream()
                .filter(f -> f.getLib().equalsIgnoreCase("all")).findAny();
        if (optionalChannelDetailbydate.isPresent()) {
            totalChannelDetailbydate = optionalChannelDetailbydate.get();
        }

        GetChannelDetailResponse response = new GetChannelDetailResponse();
        for (FlowTrendbydate channelDetailbydate : channelDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(channelDetailbydate, totalChannelDetailbydate);
            flowDetailList.add(flowDetail);
        }
        response.setData(flowDetailList);
        return response;
    }

    @Override
    public GetChannelResponse getChannelList(GetChannelRequest getChannelRequest) {
        Object objLib = queueRedisTemplate.opsForHash().get(redisConstsConfig.getProjectChannelHashKey(), getChannelRequest.getProjectName());

        String libs = "all";
        if (objLib != null) {
            libs = objLib.toString();
        }
        List<Channel> channelList = new ArrayList<>();
        String[] libArr = libs.split(",");
        for (String lib : libArr) {
            Channel channel = new Channel();
            channel.setName(lib);
            channel.setDisplayName(lib);
            channelList.add(channel);
        }

        int ordernum = 100;
        LinkedHashMap<String, String> libTypeMap = clklogApiSetting.getLibTypeMap();
        List<String> keyList = new ArrayList<>(libTypeMap.keySet());
        for (Channel channel : channelList) {
            String key = channel.getName().toLowerCase(Locale.ROOT);
            if (libTypeMap.containsKey(key)) {
                channel.setDisplayName(libTypeMap.get(key).split(",")[1]);
                channel.setOrdernum(keyList.indexOf(channel.getName().toLowerCase(Locale.ROOT)) + 1);
            } else {
                channel.setDisplayName(channel.getName());
                channel.setOrdernum(ordernum++);
            }
        }
        channelList = channelList.stream().sorted(Comparator.comparingInt(Channel::getOrdernum)).collect(Collectors.toList());

        GetChannelResponse response = new GetChannelResponse();

        response.setData(channelList);
        return response;
    }

    @Override
    public GetChannelOverviewResponse getChannelOverview(GetChannelOverviewRequest getChannelOverviewRequest) {
        GetChannelOverviewResponse response = new GetChannelOverviewResponse();
        ChannelOverviewData channelOverviewData = new ChannelOverviewData();
        List<ChannelOverview> channleOverviewList = new ArrayList<>();

        List<String> timeScopeList = new ArrayList<>();
        List<String> timeTypeList = new ArrayList<>(Arrays.asList("currentWeek",
                "previousWeek", "currentMonth", "previousMonth", "currentYear", "previousYear", "all"));
        List<TimeTypeScope> timeTypeScopeList = new ArrayList<>();
        for (String timeType : timeTypeList) {
            long[] firstAndEnds = TimeUtils.getCurrentTimeUtils(timeType, getChannelOverviewRequest.getEndTime());
            String startTime = this.yMdFORMAT.get().format(firstAndEnds[0]);
            long end = firstAndEnds[1];
            long endTimeTs = getChannelOverviewRequest.getEndTime().getTime();
            if (end > endTimeTs) {
                end = endTimeTs;
            }
            String endTime = this.yMdFORMAT.get().format(end);
            if ("all".equalsIgnoreCase(timeType)) {
                timeScopeList.add(endTime);
            } else {
                timeScopeList.add(startTime + " " + endTime);
            }
            TimeTypeScope timeTypeScope = new TimeTypeScope();
            timeTypeScope.setTimeType(timeType);
            timeTypeScope.setStartTime(startTime);
            timeTypeScope.setEndTime(endTime);
            timeTypeScopeList.add(timeTypeScope);
        }

        String sql = "select lib AS channel, pv, ip_count, visit_count, uv, new_uv, visit_time, bounce_count, time_scope, uv_count, time_type from channel_overview where project_name=:project_name and time_scope in (:time_scope)";

        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String projectName = getChannelOverviewRequest.getProjectName();
        if (StringUtils.isBlank(projectName)) {
            projectName = clklogApiSetting.getProjectName();
        }
        paramMap.addValue("project_name", projectName);
        paramMap.addValue("time_scope", timeScopeList);
        List<ChannelStatDetail> channelStatDetailList = clickHouseJdbcTemplate.query(sql, paramMap,
                new BeanPropertyRowMapper<ChannelStatDetail>(ChannelStatDetail.class));
        Optional<ChannelStatDetail> totalOpt = Optional.of(new ChannelStatDetail());
        ChannelStatDetail total = new ChannelStatDetail();
        total.setStatTime(yMdFORMAT.get().format(getChannelOverviewRequest.getEndTime()));
        for (TimeTypeScope timeTypeScope : timeTypeScopeList) {
            if ("all".equalsIgnoreCase(timeTypeScope.getTimeType())) {
                totalOpt = channelStatDetailList.stream().filter(f -> f.getTimeType().equalsIgnoreCase(timeTypeScope.getTimeType())).findAny();
                if (totalOpt.isPresent()) {
                    total = totalOpt.get();
                    if (totalOpt.isPresent()) {
                        total = totalOpt.get();
                        if (total.getVisitCount() > 0) {
                            float avgPv = total.getPv() * 1.0f / total.getVisitCount();
                            total.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

                            float avgVisitTime = total.getVisitTime() * 1.0f / total.getVisitCount();
                            total.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                            float bounceRate = total.getBounceCount() * 1.0f / total.getVisitCount();
                            total.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
                        }
                    }
                }
            } else {
                List<ChannelStatDetail> channelStatDetailSubList = channelStatDetailList.stream().filter(f -> f.getTimeType().equalsIgnoreCase(timeTypeScope.getTimeType()) && f.getTimeScope().equalsIgnoreCase(timeTypeScope.getStartTime() + " " + timeTypeScope.getEndTime())).collect(Collectors.toList());

                for (ChannelStatDetail channelStatDetail : channelStatDetailSubList) {
                    channelStatDetail.setChannel(getLibTypeName(channelStatDetail.getChannel()));
                    if (channelStatDetail.getVisitCount() > 0) {
                        float avgPv = channelStatDetail.getPv() * 1.0f / channelStatDetail.getVisitCount();
                        channelStatDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

                        float avgVisitTime = channelStatDetail.getVisitTime() * 1.0f / channelStatDetail.getVisitCount();
                        channelStatDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                        float bounceRate = channelStatDetail.getBounceCount() * 1.0f / channelStatDetail.getVisitCount();
                        channelStatDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
                    }
                }
                ChannelOverview channelOverview = new ChannelOverview();
                channelOverview.setTimeType(timeTypeScope.getTimeType());
                channelOverview.setStatDate(timeTypeScope.getStartTime() + " ~ " + timeTypeScope.getEndTime());
                channelOverview.setRows(channelStatDetailSubList);
                channleOverviewList.add(channelOverview);
            }
        }

        channelOverviewData.setRows(channleOverviewList);

        channelOverviewData.setTotalFlowDetail(total);
        response.setData(channelOverviewData);
        return response;
    }

    private List<ChannelOverview> getChannelOverview(GetChannelOverviewRequest getChannelOverviewRequest,
                                                     List<String> timeTypeList) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String projectName = getChannelOverviewRequest.getProjectName();
        if (StringUtils.isBlank(projectName)) {
            projectName = clklogApiSetting.getProjectName();
        }
        paramMap.addValue("projectName", projectName);

        List<TimeTypeScope> timeTypeScopeList = new ArrayList<>();
        for (int i = 1; i <= timeTypeList.size(); i++) {
            String timeType = timeTypeList.get(i - 1);
            long[] firstAndEnds = TimeUtils.getCurrentTimeUtils(timeType, getChannelOverviewRequest.getEndTime());
            String startTime = this.yMdFORMAT.get().format(firstAndEnds[0]);
            long end = firstAndEnds[1];
            long endTimeTs = getChannelOverviewRequest.getEndTime().getTime();
            if (end > endTimeTs) {
                end = endTimeTs;
            }
            String endTime = this.yMdFORMAT.get().format(end);
            paramMap.addValue("timetype" + i, timeType);
            paramMap.addValue("timetype" + i + "_start", startTime);
            paramMap.addValue("timetype" + i + "_end", endTime);

            TimeTypeScope timeTypeScope = new TimeTypeScope();
            timeTypeScope.setTimeType(timeType);
            timeTypeScope.setStartTime(startTime);
            timeTypeScope.setEndTime(endTime);
            timeTypeScopeList.add(timeTypeScope);
        }
        List<ChannelStatDetail> channelStatDetailList = clickHouseJdbcTemplate.query(channelNativeQuery.getQueryChannelOverview(), paramMap,
                new BeanPropertyRowMapper<ChannelStatDetail>(ChannelStatDetail.class));
        List<ChannelOverview> channleOverviewList = new ArrayList<>();

        for (TimeTypeScope timeTypeScope : timeTypeScopeList) {
            List<ChannelStatDetail> channelStatDetailSubList = channelStatDetailList.stream().filter(f -> f.getTimeScope().equalsIgnoreCase(timeTypeScope.getTimeType())).collect(Collectors.toList());

            for (ChannelStatDetail channelStatDetail : channelStatDetailSubList) {
                channelStatDetail.setChannel(getLibTypeName(channelStatDetail.getChannel()));
                if (channelStatDetail.getVisitCount() > 0) {
                    float avgPv = channelStatDetail.getPv() * 1.0f / channelStatDetail.getVisitCount();
                    channelStatDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

                    float avgVisitTime = channelStatDetail.getVisitTime() * 1.0f / channelStatDetail.getVisitCount();
                    channelStatDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                    float bounceRate = channelStatDetail.getBounceCount() * 1.0f / channelStatDetail.getVisitCount();
                    channelStatDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
                }
            }
            ChannelOverview channelOverview = new ChannelOverview();
            channelOverview.setTimeType(timeTypeScope.getTimeType());
            channelOverview.setStatDate(timeTypeScope.getStartTime() + " ~ " + timeTypeScope.getEndTime());
            channelOverview.setRows(channelStatDetailSubList);
            channleOverviewList.add(channelOverview);
        }
        return channleOverviewList;
    }

    @Override
    public GetDeviceDetailPageResponse getDeviceDetailPageList(GetDeviceDetailPageRequest getDeviceDetailPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select device,sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from device_detail_bydate t";
        String getSummarySql = "select sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from device_detail_bydate t";
        String getCountSql = "select countDistinct(device) from device_detail_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getDeviceDetailPageRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getDeviceDetailPageRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getDeviceDetailPageRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getDeviceDetailPageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getDeviceDetailPageRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getDeviceDetailPageRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getDeviceDetailPageRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.device<>'all' and " + where;
            getSummarySql += " where t.device='all' and " + where;
            getCountSql += " where t.device<>'all' and " + where;
        }
        getListSql += " group by t.device";
        String sortSql = SortType.getSortSql(SortType.DeviceDetail, getDeviceDetailPageRequest.getSortName(),
                getDeviceDetailPageRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit "
                + (getDeviceDetailPageRequest.getPageNum() - 1) * getDeviceDetailPageRequest.getPageSize() + ","
                + getDeviceDetailPageRequest.getPageSize();
        List<DeviceDetailbydate> deviceDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<DeviceDetailbydate>(DeviceDetailbydate.class));

        List<DeviceDetailbydate> summaryDeviceDetailbydateList = clickHouseJdbcTemplate.query(getSummarySql, paramMap,
                new BeanPropertyRowMapper<DeviceDetailbydate>(DeviceDetailbydate.class));

        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);
        DeviceDetailbydate totalDeviceDetailbydate = null;
        if (summaryDeviceDetailbydateList.size() > 0) {
            totalDeviceDetailbydate = summaryDeviceDetailbydateList.get(0);
        }

        List<FlowDetail> flowDetailList = new ArrayList<>();

        GetDeviceDetailPageResponse response = new GetDeviceDetailPageResponse();
        GetDeviceDetailPageResponseData responseData = new GetDeviceDetailPageResponseData();
        for (DeviceDetailbydate deviceDetailbydate : deviceDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(deviceDetailbydate, totalDeviceDetailbydate);
            flowDetail.setDevice(StringUtils.isEmpty(deviceDetailbydate.getDevice()) ? Constants.DEFAULT_DEVICE
                    : deviceDetailbydate.getDevice());
            flowDetailList.add(flowDetail);
        }
        responseData.setTotal(total);
        responseData.setRows(flowDetailList);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetSourceWebsiteTop10Response getSourceWebSiteTop10(
            GetSourceWebsiteDetailRequest getSourceWebsiteDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sourcesite,sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from sourcesite_detail_bydate_internal t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getSourceWebsiteDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getSourceWebsiteDetailRequest.getStartTime(), paramMap,
                where);
        where = FilterBuildUtils.buildStatDateEndFilter(getSourceWebsiteDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getSourceWebsiteDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getSourceWebsiteDetailRequest.getVisitorType(), paramMap,
                where);
        where = FilterBuildUtils.buildCountryFilter(getSourceWebsiteDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getSourceWebsiteDetailRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where (t.latest_referrer='all' and t.sourcesite='all' or (t.latest_referrer<>'all' and t.sourcesite<>'all')) "+ where;
        }
        getListSql += " group by t.sourcesite order by pv desc limit 11";

        List<SourcesiteDetailbydate> sourcesiteDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<SourcesiteDetailbydate>(SourcesiteDetailbydate.class));

        SourcesiteDetailbydate totalSourcesiteDetailbydate = null;
        Optional<SourcesiteDetailbydate> optionalSourcesiteDetailbydate = sourcesiteDetailbydateList.stream()
                .filter(f -> f.getSourcesite().equalsIgnoreCase("all")).findAny();
        if (optionalSourcesiteDetailbydate.isPresent()) {
            totalSourcesiteDetailbydate = optionalSourcesiteDetailbydate.get();
            totalSourcesiteDetailbydate.setSourcesite("all");
        }

        List<FlowDetail> flowDetailList = new ArrayList<>();

        GetSourceWebsiteTop10Response response = new GetSourceWebsiteTop10Response();
        for (SourcesiteDetailbydate sourcesiteDetailbydate : sourcesiteDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(sourcesiteDetailbydate, totalSourcesiteDetailbydate);
            flowDetail.setSourcesite(sourcesiteDetailbydate.getSourcesite());
            flowDetail.setLatestReferrer(sourcesiteDetailbydate.getLatestReferrer());
            if (!flowDetail.getSourcesite().equalsIgnoreCase("all")) {
                flowDetailList.add(flowDetail);
            }
        }
        response.setData(flowDetailList);
        return response;
    }

    @Override
    public GetSourceWebsiteTotalResponse getSourceWebSiteTotal(
            GetSourceWebsiteDetailRequest getSourceWebsiteDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from sourcesite_detail_bydate_internal t";
        String where = " t.sourcesite='all' and t.latest_referrer='all'";

        where = FilterBuildUtils.buildChannelFilter(getSourceWebsiteDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getSourceWebsiteDetailRequest.getStartTime(), paramMap,
                where);
        where = FilterBuildUtils.buildStatDateEndFilter(getSourceWebsiteDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getSourceWebsiteDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getSourceWebsiteDetailRequest.getVisitorType(), paramMap,
                where);
        where = FilterBuildUtils.buildCountryFilter(getSourceWebsiteDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getSourceWebsiteDetailRequest.getProvince(), paramMap, where);

        getListSql += " where " + where;

        List<SourcesiteDetailbydate> sourcesiteDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<SourcesiteDetailbydate>(SourcesiteDetailbydate.class));

        SourcesiteDetailbydate totalSourcesiteDetailbydate = null;
        if (sourcesiteDetailbydateList.size() > 0) {
            totalSourcesiteDetailbydate = sourcesiteDetailbydateList.get(0);
        }

        GetSourceWebsiteTotalResponse response = new GetSourceWebsiteTotalResponse();
        FlowDetail flowDetail = assemblyFlowDetail(totalSourcesiteDetailbydate, totalSourcesiteDetailbydate);

        response.setData(flowDetail);
        return response;
    }

    @Override
    public GetVisitorDetailResponse getVisitorDetail(GetVisitorDetailRequest getVisitorDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.is_first_day as is_first_day,sum(pv) as pv,sum(uv) as uv,sum(ip_count) as ip_count,sum(visit_time) as visit_time,sum(visit_count) as visit_count,sum(new_uv) as new_uv,sum(bounce_count) as bounce_count from visitor_detail_bydate t";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getVisitorDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitorDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitorDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitorDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitorDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitorDetailRequest.getProvince(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " group by t.is_first_day ";
        List<VisitorDetailbydate> visitorDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<VisitorDetailbydate>(VisitorDetailbydate.class));
        GetVisitorDetailResponse response = new GetVisitorDetailResponse();
        VisitorDetailbydate totalVisitorDetailbydate = null;
        Optional<VisitorDetailbydate> optionalVisitorDetailbydate = visitorDetailbydateList.stream()
                .filter(f -> f.getIsFirstDay().equalsIgnoreCase("all")).findAny();
        if (optionalVisitorDetailbydate.isPresent()) {
            totalVisitorDetailbydate = optionalVisitorDetailbydate.get();
        }

        List<FlowDetail> visitorDetailList = new ArrayList<FlowDetail>();
        for (VisitorDetailbydate visitorDetailbydate : visitorDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(visitorDetailbydate, totalVisitorDetailbydate);
            flowDetail.setVisitorType(VisitorType.getName(visitorDetailbydate.getIsFirstDay()));
            visitorDetailList.add(flowDetail);
        }
        response.setData(visitorDetailList);
        return response;
    }

    @Override
    public GetVisitorTotalResponse getVisitorTotal(GetVisitorDetailRequest getVisitorDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListVisitorDetailSql = "select sum(uv) as uv,sum(new_uv) as newUv from visitor_detail_bydate t ";
        String getListVisitorLifeSql = "select sum(revisit_uv) as revisitUv,sum(silent_uv) as silentUv,sum(churn_uv) as churnUv from visitor_life_bydate t ";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getVisitorDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitorDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitorDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitorDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitorDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitorDetailRequest.getProvince(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListVisitorLifeSql += " where  " + where.substring(4);
        }
        where = FilterBuildUtils.buildVisitorTypeFilter(getVisitorDetailRequest.getVisitorType(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {

            getListVisitorDetailSql += " where " + where.substring(4);
        }

        VisitorDetailbydate visitorDetailbydate = clickHouseJdbcTemplate.queryForObject(getListVisitorDetailSql,
                paramMap, new BeanPropertyRowMapper<VisitorDetailbydate>(VisitorDetailbydate.class));
        VisitorLifebydate visitorLifebydate = clickHouseJdbcTemplate.queryForObject(getListVisitorLifeSql, paramMap,
                new BeanPropertyRowMapper<VisitorLifebydate>(VisitorLifebydate.class));
        GetVisitorTotalResponse response = new GetVisitorTotalResponse();
        VisitorTotal visitorTotal = new VisitorTotal();
        if (visitorDetailbydate != null) {
            visitorTotal.setUv(visitorDetailbydate.getUv());
            visitorTotal.setNewUv(visitorDetailbydate.getNewUv());
            if (visitorDetailbydate.getUv() > 0) {
                float visitRate = visitorDetailbydate.getNewUv() * 1.0f / visitorDetailbydate.getUv();
                visitorTotal.setVisitRate(Float.parseFloat(decimalFormat.get().format(visitRate)));
            }

        }
        if (visitorLifebydate != null
                && !VisitorType.New.getName().equalsIgnoreCase(getVisitorDetailRequest.getVisitorType())) {
            visitorTotal.setChurn(visitorLifebydate.getChurnUv());
            visitorTotal.setRevisit(visitorLifebydate.getRevisitUv());
            visitorTotal.setSilent(visitorLifebydate.getSilentUv());
        }
        response.setData(visitorTotal);
        return response;
    }

    @Override
    public GetVisitorChannelResponse getVisitorChannel(GetVisitorChannelRequest getVisitorChannelRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.lib as lib,sum(pv) as pv,sum(uv) as uv,sum(ip_count) as ip_count,sum(visit_time) as visit_time,sum(visit_count) as visit_count,sum(new_uv) as new_uv,sum(bounce_count) as bounce_count from visitor_detail_bydate t";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getVisitorChannelRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitorChannelRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitorChannelRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitorChannelRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitorChannelRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitorChannelRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getVisitorChannelRequest.getVisitorType(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " group by t.lib ";
        List<VisitorDetailbydate> visitorDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<VisitorDetailbydate>(VisitorDetailbydate.class));
        GetVisitorChannelResponse response = new GetVisitorChannelResponse();
        List<GetVisitorChannelResponseData> getVisitorChannelResponseList = new ArrayList<GetVisitorChannelResponseData>();
        for (VisitorDetailbydate visitorDetailbydate : visitorDetailbydateList) {
            GetVisitorChannelResponseData getVisitorChannelResponseData = new GetVisitorChannelResponseData();
            getVisitorChannelResponseData.setChannel(getLibTypeName(visitorDetailbydate.getLib()));

            FlowDetail flowDetail = assemblyFlowDetail(visitorDetailbydate, visitorDetailbydate);
            VisitorChannel visitorChannel = new VisitorChannel();
            visitorChannel.setAvgPv(flowDetail.getAvgPv());
            visitorChannel.setAvgVisitTime(flowDetail.getAvgVisitTime());
            visitorChannel.setBounceRate(flowDetail.getBounceRate());
            visitorChannel.setIpCount(flowDetail.getIpCount());
            visitorChannel.setPv(flowDetail.getPv());
            visitorChannel.setUv(flowDetail.getUv());
            visitorChannel.setVisitCount(flowDetail.getVisitCount());
            getVisitorChannelResponseData.setVisitorChannel(visitorChannel);
            getVisitorChannelResponseList.add(getVisitorChannelResponseData);
        }
        response.setData(getVisitorChannelResponseList);
        return response;
    }

    @Override
    public GetVisitorListPageResponse getVisitorList(GetVisitorListPageRequest getVisitorListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(visit_count) as visit_count,sum(visit_time) as visit_time,max(latest_time) as latest_time from visitor_detail_byinfo t";
        String getListSql = "select t.distinct_id as distinct_id,t.is_first_day as is_first_day," + selectSql;
        String getCountSql = "select count(1) from (select t.distinct_id as distinct_id from visitor_detail_byinfo t";
        String where = "";

        where = FilterBuildUtils.buildChannelByAllFilter(getVisitorListPageRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getVisitorListPageRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitorListPageRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitorListPageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryByFuzzyFilter(getVisitorListPageRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByFuzzyFilter(getVisitorListPageRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeByAllFilter(getVisitorListPageRequest.getVisitorType(), paramMap,
                where);
        where = FilterBuildUtils.buildDistinctIdFilter(getVisitorListPageRequest.getDistinctId(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.pv > 0 and t.visit_count > 0 and " + where;
            getCountSql += " where t.pv > 0 and t.visit_count > 0 and " + where;
        }
        getListSql += " group by t.distinct_id,t.is_first_day";
        String sortSql = SortType.getSortSql(SortType.VisitorList, getVisitorListPageRequest.getSortName(),
                getVisitorListPageRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit " + (getVisitorListPageRequest.getPageNum() - 1) * getVisitorListPageRequest.getPageSize()
                + "," + getVisitorListPageRequest.getPageSize();

        getCountSql += " group by t.distinct_id,t.is_first_day)";
        List<VisitorDetailbyinfo> visitorDetailbyinfoList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<VisitorDetailbyinfo>(VisitorDetailbyinfo.class));

        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);

        List<VisitorList> visitorListList = new ArrayList<>();

        GetVisitorListPageResponse response = new GetVisitorListPageResponse();
        GetVisitorListPageResponseData responseData = new GetVisitorListPageResponseData();
        for (VisitorDetailbyinfo visitorDetailbyinfo : visitorDetailbyinfoList) {
            VisitorList visitorList = new VisitorList();
            if (visitorDetailbyinfo.getVisitCount() > 0) {
                float avgPv = visitorDetailbyinfo.getPv() * 1.0f / visitorDetailbyinfo.getVisitCount();
                visitorList.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
            }

            visitorList.setDistinctId(visitorDetailbyinfo.getDistinctId());
            visitorList.setVisitorType(isFirstDayToConvert(visitorDetailbyinfo.getIsFirstDay()));
            visitorList.setLatestTime(visitorDetailbyinfo.getLatestTime());
            visitorList.setPv(visitorDetailbyinfo.getPv());
            visitorList.setVisitCount(visitorDetailbyinfo.getVisitCount());
            visitorList.setVisitTime(visitorDetailbyinfo.getVisitTime());
            visitorListList.add(visitorList);
        }
        responseData.setRows(visitorListList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetVisitorSessionListPageResponse getVisitorSessionList(
            GetVisitorSessionListPageRequest getVisitorSessionListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.distinct_id,t.event_session_id,t.sourcesite,t.searchword,t.client_ip,t.province,t.pv,t.first_time,t.visit_time,t.pv from visitor_detail_bysession t";
        String getCountSql = "select count(1) from visitor_detail_bysession t";
        List<VisitorDetailbysession> visitorDetailbysessionList = new ArrayList<VisitorDetailbysession>();
        Long total = 0L;
        StringBuilder whereBuilder = new StringBuilder();
        if (StringUtils.isNotBlank(getVisitorSessionListPageRequest.getDistinctId())) {
            whereBuilder.append(" and t.distinct_id = (:distinctId)");
            paramMap.addValue("distinctId", getVisitorSessionListPageRequest.getDistinctId());
        }
        if (StringUtils.isNotBlank(getVisitorSessionListPageRequest.getProjectName())) {
            whereBuilder.append(" and t.project_name = (:projectName)");
            paramMap.addValue("projectName", getVisitorSessionListPageRequest.getProjectName());
        }

        whereBuilder.append(" and pv > 0");
        String whereClause = whereBuilder.toString().substring(4);
        getListSql += " where " + whereClause;
        getCountSql += " where " + whereClause;
        getListSql += " order by first_time desc limit "
                + (getVisitorSessionListPageRequest.getPageNum() - 1)
                * getVisitorSessionListPageRequest.getPageSize()
                + "," + getVisitorSessionListPageRequest.getPageSize();
        visitorDetailbysessionList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<VisitorDetailbysession>(VisitorDetailbysession.class));
        total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);

        List<VisitorSession> visitorSessionListList = new ArrayList<>();
        GetVisitorSessionListPageResponse response = new GetVisitorSessionListPageResponse();
        GetVisitorSessionListPageResponseData responseData = new GetVisitorSessionListPageResponseData();
        for (VisitorDetailbysession visitorDetailbysession : visitorDetailbysessionList) {
            VisitorSession visitorSession = new VisitorSession();
            visitorSession.setDistinctId(visitorDetailbysession.getDistinctId());

            visitorSession.setFirstTime(visitorDetailbysession.getFirstTime());
            visitorSession.setVisitTime(visitorDetailbysession.getVisitTime());
            visitorSession.setEventSessionId(visitorDetailbysession.getEventSessionId());
            visitorSession.setPv(visitorDetailbysession.getPv());

            visitorSession.setSourcesite(visitorDetailbysession.getSourcesite());
            visitorSession.setSearchword(visitorDetailbysession.getSearchword());
            List<VisitorSessionDetail> rows = new ArrayList<VisitorSessionDetail>();
            if (StringUtils.isNotBlank(visitorDetailbysession.getClientIp())) {
                String[] clientIps = visitorDetailbysession.getClientIp().split(",", -1);
                String[] provinces = visitorDetailbysession.getProvince().split(",", -1);
                for (int i = 0; i < clientIps.length; i++) {
                    VisitorSessionDetail detail = new VisitorSessionDetail();
                    detail.setClientIp(clientIps[i]);
                    detail.setProvince(provinces[i]);
                    rows.add(detail);
                }
            }
            visitorSession.setRows(rows);
            visitorSessionListList.add(visitorSession);
        }
        responseData.setRows(visitorSessionListList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    private VisitorDetailbysession getVisitorSession(String distinctId, String eventSessionId, String projectName) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.distinct_id as distinct_id,t.event_session_id as event_session_id,t.stat_date as stat_date from visitor_detail_bysession t";
        VisitorDetailbysession visitorDetailbysession = null;
        if (StringUtils.isNotBlank(distinctId) && StringUtils.isNotBlank(eventSessionId)) {
            getListSql += " where t.distinct_id = (:distinctId) and t.event_session_id = (:eventSessionId) ";
            if (StringUtils.isNotBlank(projectName)) {
                getListSql += "and t.project_name = :projectName";
                paramMap.addValue("projectName", projectName);
            }
            getListSql += " order by stat_date asc limit 1";
            paramMap.addValue("distinctId", distinctId);
            paramMap.addValue("eventSessionId", eventSessionId);
            List<VisitorDetailbysession> visitorDetailbysessionList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                    new BeanPropertyRowMapper<VisitorDetailbysession>(VisitorDetailbysession.class));
            visitorDetailbysession = (visitorDetailbysessionList != null && visitorDetailbysessionList.size() > 0)
                    ? visitorDetailbysessionList.get(0)
                    : new VisitorDetailbysession();
        }
        return visitorDetailbysession;
    }

    @Override
    public GetVisitorSessionUriListPageResponse getVisitorSessionUriList(
            GetVisitorSessionUriListPageRequest getVisitorSessionUriListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.distinct_id as distinct_id,t.raw_url as uri,t.event_session_id as event_session_id,t.log_time as log_time,t.title as title from log_analysis t ";
        List<LogAnalysisbydate> logAnalysisbydateList = new ArrayList<LogAnalysisbydate>();
        Long total = 0L;
        if (StringUtils.isNotBlank(getVisitorSessionUriListPageRequest.getDistinctId())
                && StringUtils.isNotBlank(getVisitorSessionUriListPageRequest.getEventSessionId())) {
            StringBuilder whereBuilder = new StringBuilder(
                    " where t.event in('$pageview','$AppViewScreen','$MPViewScreen') and t.distinct_id = (:distinctId)  and t.event_session_id = (:eventSessionId) ");
            paramMap.addValue("distinctId", getVisitorSessionUriListPageRequest.getDistinctId());
            paramMap.addValue("eventSessionId", getVisitorSessionUriListPageRequest.getEventSessionId());
            if (StringUtils.isNotBlank(getVisitorSessionUriListPageRequest.getProjectName())) {
                whereBuilder.append(" and t.project_name = (:projectName) ");
                paramMap.addValue("projectName", getVisitorSessionUriListPageRequest.getProjectName());
            }
            getListSql += whereBuilder.toString();
            String sessionStartDate = "";
            if (getVisitorSessionUriListPageRequest.getFirstTime() != null) {
                sessionStartDate = this.yMdFORMAT.get().format(getVisitorSessionUriListPageRequest.getFirstTime());
            } else {
                VisitorDetailbysession visitorDetailbysession = getVisitorSession(
                        getVisitorSessionUriListPageRequest.getDistinctId(),
                        getVisitorSessionUriListPageRequest.getEventSessionId(),
                        getVisitorSessionUriListPageRequest.getProjectName());
                if (visitorDetailbysession.getStatDate() != null) {
                    sessionStartDate = this.yMdFORMAT.get().format(visitorDetailbysession.getStatDate());
                }
            }
            if (StringUtils.isNotBlank(sessionStartDate)) {
                getListSql += " and t.stat_date>=:statDate";
                paramMap.addValue("statDate", sessionStartDate);
            }
            getListSql += " order by t.log_time asc limit "
                    + (getVisitorSessionUriListPageRequest.getPageNum() - 1)
                    * getVisitorSessionUriListPageRequest.getPageSize()
                    + "," + getVisitorSessionUriListPageRequest.getPageSize();
            logAnalysisbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                    new BeanPropertyRowMapper<LogAnalysisbydate>(LogAnalysisbydate.class));
        }
        List<VisitorSessionUri> visitorSessionUriListList = new ArrayList<>();
        GetVisitorSessionUriListPageResponse response = new GetVisitorSessionUriListPageResponse();
        GetVisitorSessionUriListPageResponseData responseData = new GetVisitorSessionUriListPageResponseData();
        for (LogAnalysisbydate logAnalysisbydate : logAnalysisbydateList) {
            VisitorSessionUri visitorSessionUri = new VisitorSessionUri();
            visitorSessionUri.setDistinctId(logAnalysisbydate.getDistinctId());
            visitorSessionUri.setUri(logAnalysisbydate.getUri());
            visitorSessionUri.setTitle(logAnalysisbydate.getTitle());
            visitorSessionUri.setEventSessionId(logAnalysisbydate.getEventSessionId());
            visitorSessionUri.setLogTime(logAnalysisbydate.getLogTime());
            visitorSessionUriListList.add(visitorSessionUri);
        }
        responseData.setRows(visitorSessionUriListList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetLogAnalysisListPageResponse getLogAnalysisList(
            GetLogAnalysisListPageRequest getLogAnalysisListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.distinct_id as distinct_id,t.url as uri,t.event_session_id as event_session_id,t.log_time as log_time,t.title as title,t.client_ip as clientIp,t.country as country,t.province as province,t.os as os,t.browser as browser,t.manufacturer as manufacturer,t.url_path as url_path,t.referrer_host as referrer_host,t.latest_referrer as latest_referrer from log_analysis t ";
        String getCountSql = "select count(1) from log_analysis t ";
        String where = "";
        Timestamp yesterday = TimeUtils.getCurrentYesterday();
        where = FilterBuildUtils.buildChannelByAllFilter(getLogAnalysisListPageRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(yesterday, paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getLogAnalysisListPageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryByAllFilter(getLogAnalysisListPageRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByAllFilter(getLogAnalysisListPageRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeByAllFilter(getLogAnalysisListPageRequest.getVisitorType(), paramMap,
                where);
        where += " and t.log_time>=:logtime";
        paramMap.addValue("logtime", this.yMdHmsFORMAT.get().format(yesterday));
        if (StringUtils.isNotBlank(where)) {
            getListSql += " where t.event in('$pageview','$AppViewScreen','$MPViewScreen') " + where;
            getCountSql += " where t.event in('$pageview','$AppViewScreen','$MPViewScreen') " + where;
        }
        getListSql += " order by t.log_time desc limit "
                + (getLogAnalysisListPageRequest.getPageNum() - 1) * getLogAnalysisListPageRequest.getPageSize() + ","
                + getLogAnalysisListPageRequest.getPageSize();

        List<LogAnalysisbydate> logAnalysisbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<LogAnalysisbydate>(LogAnalysisbydate.class));
        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);

        List<LogAnalysis> logAnalysisList = new ArrayList<>();
        GetLogAnalysisListPageResponse response = new GetLogAnalysisListPageResponse();
        GetLogAnalysisListPageResponseData responseData = new GetLogAnalysisListPageResponseData();
        for (LogAnalysisbydate logAnalysisbydate : logAnalysisbydateList) {
            LogAnalysis logAnalysis = new LogAnalysis();
            logAnalysis.setDistinctId(logAnalysisbydate.getDistinctId());
            logAnalysis.setUri(logAnalysisbydate.getUri());
            logAnalysis.setTitle(logAnalysisbydate.getTitle());
            logAnalysis.setEventSessionId(logAnalysisbydate.getEventSessionId());
            logAnalysis.setLogTime(logAnalysisbydate.getLogTime());
            logAnalysis.setClientIp(logAnalysisbydate.getClientIp());
            logAnalysis.setCountry(logAnalysisbydate.getCountry());
            logAnalysis.setProvince(logAnalysisbydate.getProvince());
            logAnalysis.setOs(logAnalysisbydate.getOs());
            logAnalysis.setBrowser(logAnalysisbydate.getBrowser());
            logAnalysis.setManufacturer(logAnalysisbydate.getManufacturer());
            logAnalysis.setUriPath(logAnalysisbydate.getUrlPath());
            logAnalysis.setReferrerHost(logAnalysisbydate.getReferrerHost());
            logAnalysis.setLatestReferrer(logAnalysisbydate.getLatestReferrer());
            logAnalysisList.add(logAnalysis);
        }
        responseData.setRows(logAnalysisList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetLogAnalysisSessionListPageResponse getLogAnalysisListGroupByEventSessionId(
            GetLogAnalysisSessionListPageRequest getLogAnalysisSessionListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.distinct_id as distinct_id,count(1) as uri_count,t.event_session_id as event_session_id,max(log_time) as log_time,groupUniqArray(CONCAT(client_ip,',',province)) as clientIp,groupUniqArray(manufacturer) as manufacturer,groupUniqArray(latest_referrer) as latest_referrer from log_analysis t ";
        String getCountSql = "select countDistinct(t.distinct_id,t.event_session_id) from log_analysis t ";
        Timestamp currentPreviousHoursTime = new Timestamp(TimeUtils
                .getCurrentPreviousHoursTime(getLogAnalysisSessionListPageRequest.getPreviousHour() == null ? 24
                        : getLogAnalysisSessionListPageRequest.getPreviousHour()));
        String where = "";

        where = FilterBuildUtils.buildChannelByAllFilter(getLogAnalysisSessionListPageRequest.getChannel(), paramMap,
                where);
        where = FilterBuildUtils.buildStatDateStartFilter(currentPreviousHoursTime, paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getLogAnalysisSessionListPageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryByAllFilter(getLogAnalysisSessionListPageRequest.getCountry(), paramMap,
                where);
        where = FilterBuildUtils.buildProvinceByAllFilter(getLogAnalysisSessionListPageRequest.getProvince(), paramMap,
                where);
        where = FilterBuildUtils.buildVisitorTypeByAllFilter(getLogAnalysisSessionListPageRequest.getVisitorType(),
                paramMap, where);
        where += " and t.log_time>=:logtime";
        paramMap.addValue("logtime", this.yMdHmsFORMAT.get().format(currentPreviousHoursTime));
        if (StringUtils.isNotBlank(where)) {
            getListSql += " where t.event in('$pageview','$AppViewScreen','$MPViewScreen') and t.event_session_id <> '' "
                    + where;
            getCountSql += " where t.event in('$pageview','$AppViewScreen','$MPViewScreen') and t.event_session_id <> '' "
                    + where;
        }
        getListSql += " group by distinct_id,event_session_id order by log_time desc limit "
                + (getLogAnalysisSessionListPageRequest.getPageNum() - 1)
                * getLogAnalysisSessionListPageRequest.getPageSize()
                + "," + getLogAnalysisSessionListPageRequest.getPageSize();

        List<LogAnalysisbydate> logAnalysisbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<LogAnalysisbydate>(LogAnalysisbydate.class));
        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);

        List<LogAnalysisSession> logAnalysisList = new ArrayList<>();
        GetLogAnalysisSessionListPageResponse response = new GetLogAnalysisSessionListPageResponse();
        GetLogAnalysisSessionListPageResponseData responseData = new GetLogAnalysisSessionListPageResponseData();
        List<String> invalidLatestReferrer = new ArrayList<>(Arrays.asList("取值异常","","url的domain解析失败"));
        List<String> invalidManufacturer= new ArrayList<>(Arrays.asList("取值异常",""));
        for (LogAnalysisbydate logAnalysisbydate : logAnalysisbydateList) {
            LogAnalysisSession logAnalysis = new LogAnalysisSession();
            logAnalysis.setDistinctId(logAnalysisbydate.getDistinctId());
            logAnalysis.setEventSessionId(logAnalysisbydate.getEventSessionId());
            logAnalysis.setUriCount(logAnalysisbydate.getUriCount());
            logAnalysis.setLogTime(logAnalysisbydate.getLogTime());
            logAnalysis.setClientIp(logAnalysisbydate.getClientIp());
            if (StringUtils.isNotBlank(logAnalysisbydate.getManufacturer())
                    && logAnalysisbydate.getManufacturer().length() != 2) {
                String[] manufacturers = logAnalysisbydate.getManufacturer()
                        .substring(1, logAnalysisbydate.getManufacturer().length() - 1).split(",");
                for (String manufacturer : manufacturers) {
                    if (!invalidManufacturer.contains(manufacturer)) {
                        logAnalysis.setManufacturer(manufacturer);
                    }
                }
            }
            if (StringUtils.isNotBlank(logAnalysisbydate.getLatestReferrer())
                    && logAnalysisbydate.getLatestReferrer().length() != 2) {
                String[] latestReferrers = logAnalysisbydate.getLatestReferrer()
                        .substring(1, logAnalysisbydate.getLatestReferrer().length() - 1).split(",");
                for (String latestReferrer : latestReferrers) {
                    if (!invalidLatestReferrer.contains(latestReferrer)) {
                        logAnalysis.setLatestReferrer(latestReferrer);
                    }
                }
            }
            logAnalysisList.add(logAnalysis);
        }
        responseData.setRows(logAnalysisList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetVisitorDetailinfoResponse getVisitorDetailinfo(GetVisitorDetailinfoRequest getVisitorDetailinfoRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getVisitorDetailinfoSql = "select * from visitor_detail_byinfo t ";
        if (StringUtils.isNotBlank(getVisitorDetailinfoRequest.getDistinctId())) {
            getVisitorDetailinfoSql += " where t.distinct_id = (:distinctId) ";
            paramMap.addValue("distinctId", getVisitorDetailinfoRequest.getDistinctId());
        }
        getVisitorDetailinfoSql += " order by t.latest_time desc";

        List<VisitorDetailbyinfo> visitorDetailbyinfoList = clickHouseJdbcTemplate.query(getVisitorDetailinfoSql, paramMap,
                new BeanPropertyRowMapper<VisitorDetailbyinfo>(VisitorDetailbyinfo.class));

        GetVisitorDetailinfoResponse response = new GetVisitorDetailinfoResponse();
        VisitorDetailinfo visitorDetailinfo = new VisitorDetailinfo();
        Timestamp firstTime = null;
        Timestamp latestTime = null;
        Long pv = 0L;
        Long visitCount = 0L;
        Long visitTime = 0L;
        List<String> areaInfoList =  new ArrayList<>();
        for (int i = 0; i < visitorDetailbyinfoList.size(); i++) {
            VisitorDetailbyinfo visitorDetailbyinfo = visitorDetailbyinfoList.get(i);

            if (firstTime == null || firstTime.getTime() > visitorDetailbyinfo.getFirstTime().getTime()) {
                firstTime = visitorDetailbyinfo.getFirstTime();
            }
            if (latestTime == null || latestTime.getTime() < visitorDetailbyinfo.getLatestTime().getTime()) {
                latestTime = visitorDetailbyinfo.getLatestTime();
            }
            pv += visitorDetailbyinfo.getPv();
            visitCount += visitorDetailbyinfo.getVisitCount();
            visitTime += visitorDetailbyinfo.getVisitTime();

            String[] clientIpArr = visitorDetailbyinfo.getClientIp().split(",", -1);
            String[] countryArr = visitorDetailbyinfo.getCountry().split(",", -1);
            String[] provinceArr = visitorDetailbyinfo.getProvince().split(",", -1);
            String[] cityArr = visitorDetailbyinfo.getCity().split(",", -1);
            String[] manuArr = visitorDetailbyinfo.getManufacturer().split(",", -1);

            int j = countryArr.length;
            if (i == 0) {
                visitorDetailinfo.setChannel(getLibTypeName(visitorDetailbyinfo.getLib()));
                visitorDetailinfo.setCity(cityArr[cityArr.length - 1]);
                visitorDetailinfo.setClientIp(clientIpArr[clientIpArr.length - 1]);
                visitorDetailinfo.setCountry(countryArr[countryArr.length - 1]);
                visitorDetailinfo.setDistinctId(visitorDetailbyinfo.getDistinctId());
                visitorDetailinfo.setVisitorType(isFirstDayToConvert(visitorDetailbyinfo.getIsFirstDay()));
                visitorDetailinfo.setManufacturer(manuArr[manuArr.length - 1]);
            }

            for (int k = 0; k < j; k++) {
                String areaInfo = countryArr[k] + "," + provinceArr[k] + "," + cityArr[k];
                if (!areaInfoList.contains(areaInfo)) {
                    areaInfoList.add(areaInfo);
                }
            }
        }

        if (visitCount > 0) {
            float avgPv = pv * 1.0f / visitCount;
            visitorDetailinfo.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
            float avgVisitTime = visitTime * 1.0f
                    / visitCount;
            visitorDetailinfo.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));
        }
        visitorDetailinfo.setFirstTime(firstTime);
        visitorDetailinfo.setLatestTime(latestTime);
        visitorDetailinfo.setPv(pv);
        visitorDetailinfo.setVisitCount(visitCount);
        visitorDetailinfo.setVisitTime(visitTime);

         List<VisitorArea> visitorAreaList = new ArrayList<VisitorArea>();
        for (String  areaInfo : areaInfoList) {
            String [ ] areaInfoArr = areaInfo.split(",",-1);
            VisitorArea area = new VisitorArea();
            area.setCountry(areaInfoArr[0]);
            area.setProvince(areaInfoArr[1]);
            area.setCity(areaInfoArr[2]);

            visitorAreaList.add(area);
        }
        visitorDetailinfo.setVisitorAreaList(visitorAreaList);
        response.setData(visitorDetailinfo);
        return response;
    }

    @Override
    public GetUserVisitbydateResponse getUserVisit(GetUserVisitRequest getUserVisitRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(v1_uv) as v1Uv,sum(v2_uv) as v2Uv,sum(v3_uv) as v3Uv,sum(v4_uv) as v4Uv,sum(v5_uv) as v5Uv,sum(v6_uv) as v6Uv,sum(v7_uv) as v7Uv,sum(v8_uv) as v8Uv,sum(v9_uv) as v9Uv,sum(v10_uv) as v10Uv,sum(v11_15_uv) as v11_15Uv,sum(v16_50_uv) as v16_50Uv,sum(v51_100_uv) as v51_100Uv,sum(v101_200_uv) as v101_200Uv,sum(v201_300_uv) as v201_300Uv,sum(v300_uv) as v300Uv from user_visit_stat_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getUserVisitRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getUserVisitRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getUserVisitRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserVisitRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getUserVisitRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getUserVisitRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getUserVisitRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        List<UserVisitStatbydate> userVisitbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserVisitStatbydate>(UserVisitStatbydate.class));
        GetUserVisitbydateResponse response = new GetUserVisitbydateResponse();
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
        response.setData(baseUserVisitList);

        return response;
    }

    @Override
    public GetUserPvbydateResponse getUserPv(GetUserVisitRequest getUserVisitRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(pv1_uv) as pv1Uv,sum(pv2_5_uv) as pv2_5Uv,sum(pv6_10_uv) as pv6_10Uv,sum(pv11_20_uv) as pv11_20Uv,sum(pv21_30_uv) as pv21_30Uv,sum(pv31_40_uv) as pv31_40Uv,sum(pv41_50_uv) as pv41_50Uv,sum(pv51_100_uv) as pv51_100Uv,sum(pv101_uv) as pv101Uv from user_visituri_stat_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getUserVisitRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getUserVisitRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getUserVisitRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserVisitRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getUserVisitRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getUserVisitRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getUserVisitRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        List<UserVisituriStatbydate> userPvbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserVisituriStatbydate>(UserVisituriStatbydate.class));
        GetUserPvbydateResponse response = new GetUserPvbydateResponse();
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
        response.setData(baseUserVisitList);
        return response;
    }

    @Override
    public GetUserVisitTimebydateResponse getUserVisitTime(GetUserVisitRequest getUserVisitRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(vt0_10_uv) as vt0_10Uv,sum(vt10_30_uv) as vt10_30Uv,sum(vt30_60_uv) as vt30_60Uv,sum(vt60_120_uv) as vt60_120Uv,sum(vt120_180_uv) as vt120_180Uv,sum(vt180_240_uv) as vt180_240Uv,sum(vt240_300_uv) as vt240_300Uv,sum(vt300_600_uv) as vt300_600Uv,sum(vt600_1800_uv) as vt600_1800Uv,sum(vt1800_3600_uv) as vt1800_3600Uv,sum(vt3600_uv) as vt3600Uv from user_visit_stat_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getUserVisitRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getUserVisitRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getUserVisitRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserVisitRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getUserVisitRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getUserVisitRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getUserVisitRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        List<UserVisitStatbydate> userVisitTimebydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserVisitStatbydate>(UserVisitStatbydate.class));
        GetUserVisitTimebydateResponse response = new GetUserVisitTimebydateResponse();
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
        response.setData(baseUserVisitList);
        return response;
    }

    @Override
    public GetUserVisitUribydateResponse getUserVisitUri(GetUserVisitRequest getUserVisitRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(v1_uri) as v1_uri,sum(v2_5_uri) as v2_5_uri,sum(v6_10_uri) as v6_10_uri,sum(v11_20_uri) as v11_20_uri,sum(v21_30_uri) as v21_30_uri,sum(v31_40_uri) as v31_40_uri,sum(v41_50_uri) as v41_50_uri,sum(v51_100_uri) as v51_100_uri,sum(v100_uri) as v100_uri from user_visituri_stat_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getUserVisitRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getUserVisitRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getUserVisitRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserVisitRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getUserVisitRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getUserVisitRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getUserVisitRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        List<UserVisituriStatbydate> userVisitTimebydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserVisituriStatbydate>(UserVisituriStatbydate.class));
        GetUserVisitUribydateResponse response = new GetUserVisitUribydateResponse();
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
        response.setData(baseUserVisitList);
        return response;
    }

    @Override
    public GetUserLatestTimebydateResponse getUserLatestTime(GetUserVisitRequest getUserVisitRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select countDistinct(if(p1.days_diff = 0, p1.distinct_id, NULL)) AS lt0_uv,countDistinct(if(p1.days_diff = 1, p1.distinct_id, NULL)) AS lt1_uv,countDistinct(if(p1.days_diff = 2, p1.distinct_id, NULL)) AS lt2_uv,"
                + "countDistinct(if(p1.days_diff > 2 AND p1.days_diff <=7, p1.distinct_id, NULL)) AS lt3_7_uv,countDistinct(if(p1.days_diff > 7 AND p1.days_diff <=15, p1.distinct_id, NULL)) AS lt8_15_uv,"
                + "countDistinct(if(p1.days_diff > 15 AND p1.days_diff <=30, p1.distinct_id, NULL)) AS lt16_30_uv,countDistinct(if(p1.days_diff > 30 AND p1.days_diff <=90, p1.distinct_id, NULL)) AS lt31_90_uv,"
                + "countDistinct(if(p1.days_diff > 90 AND p1.days_diff <=180, p1.distinct_id, NULL)) AS lt91_180_uv,countDistinct(if(p1.days_diff > 180 AND p1.days_diff <=365, p1.distinct_id, NULL)) AS lt181_365_uv,"
                + "countDistinct(if(p1.days_diff > 365, p1.distinct_id, NULL)) AS lt365_uv from "
                + "(select distinct_id as distinct_id,dateDiff('day',toDate(max(stat_date)),now()) as days_diff from visitor_base_bydate t ";
        String where = "";
        where = FilterBuildUtils.buildChannelByAllFilter(getUserVisitRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserVisitRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeByAllFilter(getUserVisitRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryByAllFilter(getUserVisitRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByAllFilter(getUserVisitRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " group by distinct_id) p1 ";

        List<UserLatesttimebydate> userLatesttimebydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserLatesttimebydate>(UserLatesttimebydate.class));
        GetUserLatestTimebydateResponse response = new GetUserLatestTimebydateResponse();
        List<BaseUserVisit> baseUserVisitList = new ArrayList<BaseUserVisit>();
        BaseUserVisit baseUserVisit = null;
        Long total = 0L;
        if (userLatesttimebydateList.size() > 0) {
            UserLatesttimebydate userLatesttimebydate = userLatesttimebydateList.get(0);

            total = userLatesttimebydate.getLt0Uv() + userLatesttimebydate.getLt1Uv() + userLatesttimebydate.getLt2Uv()
                    + userLatesttimebydate.getLt3_7Uv() + userLatesttimebydate.getLt8_15Uv()
                    + userLatesttimebydate.getLt16_30Uv() + userLatesttimebydate.getLt31_90Uv()
                    + userLatesttimebydate.getLt91_180Uv() + userLatesttimebydate.getLt181_365Uv()
                    + userLatesttimebydate.getLt365Uv();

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
        response.setData(baseUserVisitList);
        return response;
    }

    @Override
    public GetSourceWebsiteDetailPageResponse getSourceWebSiteDetail(
            GetSourceWebsiteDetailPageRequest getSourceWebsiteDetailPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from sourcesite_detail_bydate_internal t";
        String getListSql = "select sourcesite as sourcesite,latest_referrer as latest_referrer," + selectSql;
        String getSummarySql = "select " + selectSql;
        String getCountSql = "select countDistinct(sourcesite,latest_referrer) from sourcesite_detail_bydate_internal t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getSourceWebsiteDetailPageRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getSourceWebsiteDetailPageRequest.getStartTime(), paramMap,
                where);
        where = FilterBuildUtils.buildStatDateEndFilter(getSourceWebsiteDetailPageRequest.getEndTime(), paramMap,
                where);
        where = FilterBuildUtils.buildProjectNameFilter(getSourceWebsiteDetailPageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getSourceWebsiteDetailPageRequest.getVisitorType(), paramMap,
                where);
        where = FilterBuildUtils.buildCountryFilter(getSourceWebsiteDetailPageRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getSourceWebsiteDetailPageRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.sourcesite<>'all' and t.latest_referrer<>'all' and " + where;
            getSummarySql += " where t.sourcesite='all' and t.latest_referrer='all' and " + where;
            getCountSql += " where t.sourcesite<>'all' and t.latest_referrer<>'all' and " + where;
        }
        getListSql += " group by t.sourcesite,t.latest_referrer";
        String sortSql = SortType.getSortSql(SortType.SourceWebSiteDetail,
                getSourceWebsiteDetailPageRequest.getSortName(), getSourceWebsiteDetailPageRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit "
                + (getSourceWebsiteDetailPageRequest.getPageNum() - 1) * getSourceWebsiteDetailPageRequest.getPageSize()
                + "," + getSourceWebsiteDetailPageRequest.getPageSize();

        List<SourcesiteDetailbydate> sourcesiteDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<SourcesiteDetailbydate>(SourcesiteDetailbydate.class));

        List<SourcesiteDetailbydate> summarySourcesiteDetailbydate = clickHouseJdbcTemplate.query(getSummarySql,
                paramMap, new BeanPropertyRowMapper<SourcesiteDetailbydate>(SourcesiteDetailbydate.class));
        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);
        SourcesiteDetailbydate totalSourcesiteDetailbydate = null;
        FlowDetail totalFlowDetail = null;
        if (summarySourcesiteDetailbydate.size() > 0) {
            totalSourcesiteDetailbydate = summarySourcesiteDetailbydate.get(0);
            totalFlowDetail = assemblyFlowDetail(totalSourcesiteDetailbydate, totalSourcesiteDetailbydate);
            totalFlowDetail.setSourcesite(totalSourcesiteDetailbydate.getSourcesite());
        }

        List<FlowDetail> flowDetailList = new ArrayList<>();

        GetSourceWebsiteDetailPageResponse response = new GetSourceWebsiteDetailPageResponse();
        GetSourceWebsiteDetailPageResponseData responseData = new GetSourceWebsiteDetailPageResponseData();
        for (SourcesiteDetailbydate sourcesiteDetailbydate : sourcesiteDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(sourcesiteDetailbydate, totalSourcesiteDetailbydate);
            flowDetail.setSourcesite(sourcesiteDetailbydate.getSourcesite());
            flowDetail.setLatestReferrer(sourcesiteDetailbydate.getLatestReferrer());
            flowDetailList.add(flowDetail);
        }
        responseData.setRows(flowDetailList);
        responseData.setTotal(total);
        responseData.setSummary(totalFlowDetail);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetOsDetailResponse getOsDetail(GetOsDetailRequest getOsDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select os,sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv,sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from os_detail_bydate t";
        String where = "";

        where = FilterBuildUtils.buildChannelFilter(getOsDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getOsDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getOsDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getOsDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getOsDetailRequest.getVisitorType(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getOsDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getOsDetailRequest.getProvince(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " group by t.os ";
        String sortSql = SortType.getSortSql(SortType.DeviceDetail, getOsDetailRequest.getSortName(),
                getOsDetailRequest.getSortOrder());
        getListSql += sortSql;
        List<OsDetailbydate> osDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<OsDetailbydate>(OsDetailbydate.class));

        List<FlowDetail> flowDetailList = new ArrayList<>();

        OsDetailbydate totalOsDetailbydate = null;

        Optional<OsDetailbydate> optionalOsDetailbydate = osDetailbydateList.stream()
                .filter(f -> f.getOs().equalsIgnoreCase("all")).findAny();
        if (optionalOsDetailbydate.isPresent()) {
            totalOsDetailbydate = optionalOsDetailbydate.get();
        }

        GetOsDetailResponse response = new GetOsDetailResponse();
        for (OsDetailbydate osDetailbydate : osDetailbydateList) {
            if (osDetailbydate.getOs().equalsIgnoreCase("all")) {
                continue;
            }
            FlowDetail flowDetail = assemblyFlowDetail(osDetailbydate, totalOsDetailbydate);
            flowDetail
                    .setOs(StringUtils.isEmpty(osDetailbydate.getOs()) ? Constants.DEFAULT_OS : osDetailbydate.getOs());
            flowDetailList.add(flowDetail);
        }
        response.setData(flowDetailList);
        return response;
    }

    @Override
    public GetVisitorBaseTrendResponse getVisitorActiveTrend(GetVisitorBaseTrendRequest getVisitorBaseTrendRequest) {
        return getVisitorTrend(getVisitorBaseTrendRequest);
    }

    private GetVisitorBaseTrendResponse getVisitorTrend(GetVisitorBaseTrendRequest getVisitorBaseTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String where = " and t.time_type=:time_type";
        paramMap.addValue("time_type", getVisitorBaseTrendRequest.getTimeType());
        where = FilterBuildUtils.buildProjectNameFilter(getVisitorBaseTrendRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildChannelFilter(getVisitorBaseTrendRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitorBaseTrendRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitorBaseTrendRequest.getProvince(), paramMap, where);

        String sql = "select time_scope,time_type,type,count1,count2 from visitor_trend t";
        List<GetVisitorBaseTrend> visitorDetailList = new ArrayList<>();
        if (DimensionType.day.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            long startTime = 1688140800000L;
            if (getVisitorBaseTrendRequest.getStartTime() != null) {
                /* 获取前一天的数据 */
                startTime = getVisitorBaseTrendRequest.getStartTime().getTime() - DateUtils.MILLIS_PER_DAY;
            }
            where += " and t.time_scope>=:starttime";
            paramMap.addValue("starttime", yMdFORMAT.get().format(startTime));

            long endTime = TimeUtils.getTodayTimestamp();
            if (getVisitorBaseTrendRequest.getEndTime() != null) {
                endTime = getVisitorBaseTrendRequest.getEndTime().getTime();
            }
            where += " and t.time_scope<=:endtime";
            paramMap.addValue("endtime", yMdFORMAT.get().format(getVisitorBaseTrendRequest.getEndTime()));

            sql += " where " + where.substring(4);
            List<VisitorTrend> visitorTrendList = clickHouseJdbcTemplate.query(sql, paramMap, new BeanPropertyRowMapper<VisitorTrend>(VisitorTrend.class));

            List<VisitorBaseSummarybydate> visitorBaseSummaryDateList = getVisitorBaseSummary(getVisitorBaseTrendRequest);

            visitorDetailList = getVisitorBaseTrendByDate(getVisitorBaseTrendRequest, startTime, endTime, visitorTrendList, visitorBaseSummaryDateList);

        } else if (DimensionType.week.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            long[] startFrame = new long[]{1688313600000L, 1688832000000L};
            if (getVisitorBaseTrendRequest.getStartTime() != null) {
                long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(getVisitorBaseTrendRequest.getStartTime());
                /* 获取前一周的数据 */
                startFrame[0] = weekframe[0] - DateUtils.MILLIS_PER_DAY * 7L;
                startFrame[1] = weekframe[1] - DateUtils.MILLIS_PER_DAY * 7L;
            }
            String leftFrame = yMdFORMAT.get().format(new Timestamp(startFrame[0]));
            String rightFrame = yMdFORMAT.get().format(new Timestamp(startFrame[1]));
            where += " and t.time_scope>=:starttime";
            paramMap.addValue("starttime", leftFrame + " " + rightFrame);

            Timestamp endTime = getVisitorBaseTrendRequest.getEndTime();
            if (endTime == null) {
                endTime = TimeUtils.getToday();
            }
            long[] endFrame = TimeUtils.getCurrentWeekTimeFrame(endTime);
            if (endFrame[1] > getVisitorBaseTrendRequest.getEndTime().getTime()) {
                endFrame[1] = getVisitorBaseTrendRequest.getEndTime().getTime();
            }
            leftFrame = yMdFORMAT.get().format(new Timestamp(endFrame[0]));
            rightFrame = yMdFORMAT.get().format(new Timestamp(endFrame[1]));
            where += " and t.time_scope<=:endtime";
            paramMap.addValue("endtime", leftFrame + " " + rightFrame);

            sql += " where " + where.substring(4);
            List<VisitorTrend> visitorTrendList = clickHouseJdbcTemplate.query(
                    sql, paramMap,
                    new BeanPropertyRowMapper<VisitorTrend>(VisitorTrend.class));

            visitorDetailList = getVisitorBaseTrendByWeek(getVisitorBaseTrendRequest, startFrame, endFrame, visitorTrendList);

        } else if (DimensionType.month.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            long[] startFrame = new long[]{1688140800000L, 1690732800000L};
            if (getVisitorBaseTrendRequest.getStartTime() != null) {
                long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(getVisitorBaseTrendRequest.getStartTime());
                /* 获取前一月的数据 */
                startFrame = TimeUtils.getCurrentMonthTimeFrame(new Timestamp(monthframe[0] - DateUtils.MILLIS_PER_DAY));
            }
            String leftFrame = yMdFORMAT.get().format(new Timestamp(startFrame[0]));
            String rightFrame = yMdFORMAT.get().format(new Timestamp(startFrame[1]));
            where += " and t.time_scope>=:starttime";
            paramMap.addValue("starttime", leftFrame + " " + rightFrame);

            Timestamp endTime = getVisitorBaseTrendRequest.getEndTime();
            if (endTime == null) {
                endTime = TimeUtils.getToday();
            }
            long[] endFrame = TimeUtils.getCurrentMonthTimeFrame(endTime);
            if (endFrame[1] > getVisitorBaseTrendRequest.getEndTime().getTime()) {
                endFrame[1] = getVisitorBaseTrendRequest.getEndTime().getTime();
            }
            leftFrame = yMdFORMAT.get().format(new Timestamp(endFrame[0]));
            rightFrame = yMdFORMAT.get().format(new Timestamp(endFrame[1]));
            where += " and t.time_scope<=:endtime";
            paramMap.addValue("endtime", leftFrame + " " + rightFrame);

            sql += " where " + where.substring(4);
            List<VisitorTrend> visitorTrendList = clickHouseJdbcTemplate.query(
                    sql, paramMap,
                    new BeanPropertyRowMapper<VisitorTrend>(VisitorTrend.class));

            visitorDetailList = getVisitorBaseTrendByMonth(getVisitorBaseTrendRequest, startFrame, endFrame, visitorTrendList);
        }
        GetVisitorBaseTrendResponse responseData = new GetVisitorBaseTrendResponse();
        responseData.setData(visitorDetailList);
        return responseData;
    }

    private List<VisitorBaseSummarybydate> getVisitorBaseSummaryBySpecificDays(
            GetVisitorBaseTrendRequest getVisitorBaseTrendRequest, List<String> days) {
        List<VisitorBaseSummarybydate> visitorBaseSummaryDateList = new ArrayList<>();
        if (!days.isEmpty()) {
            MapSqlParameterSource paramMap = new MapSqlParameterSource();
            String getVisitorBaseSummarySql = "select stat_date as stat_date,uv as uv from visitor_base_summary_bydate t ";

            String where = "";
            where = FilterBuildUtils.buildChannelFilter(getVisitorBaseTrendRequest.getChannel(), paramMap, where);
            where = FilterBuildUtils.buildProjectNameFilter(getVisitorBaseTrendRequest.getProjectName(),
                    clklogApiSetting.getProjectName(), paramMap, where);
            where = FilterBuildUtils.buildCountryFilter(getVisitorBaseTrendRequest.getCountry(), paramMap, where);
            where = FilterBuildUtils.buildProvinceFilter(getVisitorBaseTrendRequest.getProvince(), paramMap, where);
            where += " and stat_date in (:stat_date)";
            paramMap.addValue("stat_date", days);

            getVisitorBaseSummarySql += " where " + where.substring(4);
            visitorBaseSummaryDateList = clickHouseJdbcTemplate.query(
                    getVisitorBaseSummarySql, paramMap,
                    new BeanPropertyRowMapper<VisitorBaseSummarybydate>(VisitorBaseSummarybydate.class));
        }
        return visitorBaseSummaryDateList;
    }

    private List<VisitorBaseSummarybydate> getVisitorBaseSummary(
            GetVisitorBaseTrendRequest getVisitorBaseTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getVisitorBaseSummarySql = "select stat_date as stat_date,sum(uv) as uv from visitor_base_summary_bydate t ";

        Timestamp startTimeYestday = TimeUtils.getCurrentYesterday(FilterBuildUtils
                .transformFilterTime(getVisitorBaseTrendRequest.getStartTime(), true, DimensionType.day.getValue()));
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getVisitorBaseTrendRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitorBaseTrendRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getVisitorBaseTrendRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getVisitorBaseTrendRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(startTimeYestday, paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getVisitorBaseTrendRequest.getEndTime(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getVisitorBaseSummarySql += " where " + where.substring(4);
        }
        getVisitorBaseSummarySql += " group by stat_date order by stat_date ";
        List<VisitorBaseSummarybydate> visitorBaseSummaryDateList = clickHouseJdbcTemplate.query(
                getVisitorBaseSummarySql, paramMap,
                new BeanPropertyRowMapper<VisitorBaseSummarybydate>(VisitorBaseSummarybydate.class));
        return visitorBaseSummaryDateList;
    }

    private List<GetVisitorBaseTrend> getVisitorBaseTrendByMonth(GetVisitorBaseTrendRequest getVisitorBaseTrendRequest, long[] startFrame, long[] endFrame, List<VisitorTrend> visitorTrendList) {
        List<String> monthFrameEndList = new ArrayList<>();
        List<GetVisitorBaseTrend> visitorDetailList = new ArrayList<>();
        long tmpTime = startFrame[0];
        if (getVisitorBaseTrendRequest != null) {
            long[] monthFrame = TimeUtils.getCurrentMonthTimeFrame(getVisitorBaseTrendRequest.getStartTime());
            tmpTime = monthFrame[0];
        }
        do {
            String timeScope = yMdFORMAT.get().format(tmpTime);
            long tmpEndTime = TimeUtils.getCurrentNextMonthFirstDay(new Timestamp(tmpTime)) - DateUtils.MILLIS_PER_DAY;
            if (tmpEndTime > endFrame[1]) {
                tmpEndTime = endFrame[1];
            }
            String tmpEndTimeStr = yMdFORMAT.get().format(tmpEndTime);
            timeScope += " " + tmpEndTimeStr;
            monthFrameEndList.add(tmpEndTimeStr);
            GetVisitorBaseTrend visitorTrendDetail = new GetVisitorBaseTrend();
            visitorTrendDetail.setStatTime(timeScope);
            String activeTimeScope = timeScope;
            Optional<VisitorTrend> optionalVisitorActivebydate = visitorTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeType().equalsIgnoreCase(DimensionType.month.getValue()) && f.getTimeScope().equalsIgnoreCase(activeTimeScope)).findAny();
            if (optionalVisitorActivebydate.isPresent()) {
                VisitorTrend visitorLifeSummarybydate = optionalVisitorActivebydate.get();

                visitorTrendDetail.setActiveCount(visitorLifeSummarybydate.getCount1());
                visitorTrendDetail.setNewCount(visitorLifeSummarybydate.getCount2());
                visitorTrendDetail.setHistoryCount(
                        visitorLifeSummarybydate.getCount1() - visitorLifeSummarybydate.getCount2());
            }

            String revisitTimeScope = timeScope;
            Optional<VisitorTrend> optionalVisitorRevisitbydate = visitorTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("revisit") && f.getTimeScope().equals(revisitTimeScope)).findAny();
            if (optionalVisitorRevisitbydate.isPresent()) {
                VisitorTrend visitorRevisitbydate = optionalVisitorRevisitbydate.get();
                visitorTrendDetail.setRevisitCount(visitorRevisitbydate.getCount1());

                long[] previousMonth = TimeUtils.getCurrentMonthTimeFrame(new Timestamp(tmpTime - DateUtils.MILLIS_PER_DAY));
                String previousMonthScope = yMdFORMAT.get().format(new Timestamp(previousMonth[0])) +
                        " " + yMdFORMAT.get().format(new Timestamp(previousMonth[1]));

                Long lYesterdayDistinctCount = 0L;
                Optional<VisitorTrend> optionalVisitorActiveYesterday = visitorTrendList.stream()
                        .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeType().equalsIgnoreCase(DimensionType.month.getValue()) && f.getTimeScope().equalsIgnoreCase(previousMonthScope)).findAny();
                if (optionalVisitorActiveYesterday.isPresent()) {
                    lYesterdayDistinctCount = optionalVisitorActiveYesterday.get().getCount1();
                }
                Long continuousActiveCount = visitorRevisitbydate.getCount2() == null ? 0
                        : visitorRevisitbydate.getCount2();
                visitorTrendDetail.setSilentCount(
                        lYesterdayDistinctCount == null ? 0 : lYesterdayDistinctCount - continuousActiveCount);
            }

            visitorDetailList.add(visitorTrendDetail);
            tmpTime = TimeUtils.getCurrentNextMonthFirstDay(new Timestamp(tmpTime));
        } while (tmpTime <= endFrame[0]);

        List<VisitorBaseSummarybydate> visitorBaseSummaryDateList = getVisitorBaseSummaryBySpecificDays(getVisitorBaseTrendRequest, monthFrameEndList);

        for (GetVisitorBaseTrend visitorTrendDetail : visitorDetailList) {
            Timestamp tmpEndTimeTs = Timestamp.valueOf(visitorTrendDetail.getStatTime().split(" ", -1)[1] + " 00:00:00");
            Optional<VisitorBaseSummarybydate> optionalVisitorBaseSummarybydate = visitorBaseSummaryDateList.stream()
                    .filter(f -> f.getStatDate().equals(tmpEndTimeTs)).findAny();
            if (optionalVisitorBaseSummarybydate.isPresent()) {
                VisitorBaseSummarybydate visitorBaseSummarybydate = optionalVisitorBaseSummarybydate.get();
                visitorTrendDetail.setUvCount(visitorBaseSummarybydate.getUv());
            }
            visitorTrendDetail.setStatTime(visitorTrendDetail.getStatTime().replace(" ", " ~ "));
        }

        return visitorDetailList;
    }

    private List<GetVisitorBaseTrend> getVisitorBaseTrendByWeek(GetVisitorBaseTrendRequest getVisitorBaseTrendRequest, long[] startFrame, long[] endFrame, List<VisitorTrend> visitorTrendList) {
        List<String> weekFrameEndList = new ArrayList<>();
        List<GetVisitorBaseTrend> visitorDetailList = new ArrayList<>();
        long tmpTime = startFrame[0];
        if (getVisitorBaseTrendRequest != null) {
            long[] weekFrame = TimeUtils.getCurrentWeekTimeFrame(getVisitorBaseTrendRequest.getStartTime());
            tmpTime = weekFrame[0];
        }
        do {
            String timeScope = yMdFORMAT.get().format(tmpTime);
            long tmpEndTime = tmpTime + DateUtils.MILLIS_PER_DAY * 6;
            if (tmpEndTime > endFrame[1]) {
                tmpEndTime = endFrame[1];
            }
            String tmpEndTimeStr = yMdFORMAT.get().format(tmpEndTime);
            timeScope += " " + tmpEndTimeStr;
            weekFrameEndList.add(tmpEndTimeStr);
            GetVisitorBaseTrend visitorTrendDetail = new GetVisitorBaseTrend();
            visitorTrendDetail.setStatTime(timeScope);
            String activeTimeScope = timeScope;
            Optional<VisitorTrend> optionalVisitorActivebydate = visitorTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeType().equalsIgnoreCase(DimensionType.week.getValue()) && f.getTimeScope().equalsIgnoreCase(activeTimeScope)).findAny();
            if (optionalVisitorActivebydate.isPresent()) {
                VisitorTrend visitorLifeSummarybydate = optionalVisitorActivebydate.get();

                visitorTrendDetail.setActiveCount(visitorLifeSummarybydate.getCount1());
                visitorTrendDetail.setNewCount(visitorLifeSummarybydate.getCount2());
                visitorTrendDetail.setHistoryCount(
                        visitorLifeSummarybydate.getCount1() - visitorLifeSummarybydate.getCount2());
            }

            String revisitTimeScope = timeScope;
            Optional<VisitorTrend> optionalVisitorRevisitbydate = visitorTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("revisit") && f.getTimeScope().equals(revisitTimeScope)).findAny();
            if (optionalVisitorRevisitbydate.isPresent()) {
                VisitorTrend visitorRevisitbydate = optionalVisitorRevisitbydate.get();
                visitorTrendDetail.setRevisitCount(visitorRevisitbydate.getCount1());

                long[] previousWeek = new long[]{tmpTime - DateUtils.MILLIS_PER_DAY * 7, tmpTime - DateUtils.MILLIS_PER_DAY};
                String previousWeekScope = yMdFORMAT.get().format(new Timestamp(previousWeek[0])) +
                        " " + yMdFORMAT.get().format(new Timestamp(previousWeek[1]));

                Long lYesterdayDistinctCount = 0L;
                Optional<VisitorTrend> optionalVisitorActiveYesterday = visitorTrendList.stream()
                        .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeType().equalsIgnoreCase(DimensionType.week.getValue()) && f.getTimeScope().equalsIgnoreCase(previousWeekScope)).findAny();
                if (optionalVisitorActiveYesterday.isPresent()) {
                    lYesterdayDistinctCount = optionalVisitorActiveYesterday.get().getCount1();
                }
                Long continuousActiveCount = visitorRevisitbydate.getCount2() == null ? 0
                        : visitorRevisitbydate.getCount2();
                visitorTrendDetail.setSilentCount(
                        lYesterdayDistinctCount == null ? 0 : lYesterdayDistinctCount - continuousActiveCount);
            }

            visitorDetailList.add(visitorTrendDetail);
            tmpTime = tmpTime + DateUtils.MILLIS_PER_DAY * 7;
        } while (tmpTime <= endFrame[0]);

        List<VisitorBaseSummarybydate> visitorBaseSummaryDateList = getVisitorBaseSummaryBySpecificDays(getVisitorBaseTrendRequest, weekFrameEndList);

        for (GetVisitorBaseTrend visitorTrendDetail : visitorDetailList) {
            Timestamp tmpEndTimeTs = Timestamp.valueOf(visitorTrendDetail.getStatTime().split(" ", -1)[1] + " 00:00:00");
            Optional<VisitorBaseSummarybydate> optionalVisitorBaseSummarybydate = visitorBaseSummaryDateList.stream()
                    .filter(f -> f.getStatDate().equals(tmpEndTimeTs)).findAny();
            if (optionalVisitorBaseSummarybydate.isPresent()) {
                VisitorBaseSummarybydate visitorBaseSummarybydate = optionalVisitorBaseSummarybydate.get();
                visitorTrendDetail.setUvCount(visitorBaseSummarybydate.getUv());
            }
            visitorTrendDetail.setStatTime(visitorTrendDetail.getStatTime().replace(" ", " ~ "));
        }
        return visitorDetailList;
    }

    private List<GetVisitorBaseTrend> getVisitorBaseTrendByDate(GetVisitorBaseTrendRequest getVisitorBaseTrendRequest, long startTime, long endTime, List<VisitorTrend> visitorTrendList, List<VisitorBaseSummarybydate> visitorBaseSummaryDateList) {
        List<GetVisitorBaseTrend> visitorDetailList = new ArrayList<>();
        long tmpTime = startTime;
        if (getVisitorBaseTrendRequest != null) {
            tmpTime = getVisitorBaseTrendRequest.getStartTime().getTime();
        }
        do {
            GetVisitorBaseTrend visitorTrendDetail = new GetVisitorBaseTrend();
            visitorTrendDetail.setStatTime(yMdFORMAT.get().format(tmpTime));
            String statDate = yMdFORMAT.get().format(tmpTime);
            Timestamp statTs = new Timestamp(tmpTime);

            Optional<VisitorTrend> optionalVisitorActivebydate = visitorTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeScope().equalsIgnoreCase(statDate)).findAny();
            if (optionalVisitorActivebydate.isPresent()) {
                VisitorTrend visitorLifeSummarybydate = optionalVisitorActivebydate.get();

                visitorTrendDetail.setActiveCount(visitorLifeSummarybydate.getCount1());
                visitorTrendDetail.setNewCount(visitorLifeSummarybydate.getCount2());
                visitorTrendDetail.setHistoryCount(
                        visitorLifeSummarybydate.getCount1() - visitorLifeSummarybydate.getCount2());
            }

            Optional<VisitorBaseSummarybydate> optionalVisitorBaseSummarybydate = visitorBaseSummaryDateList.stream()
                    .filter(f -> f.getStatDate().equals(statTs)).findAny();
            if (optionalVisitorBaseSummarybydate.isPresent()) {
                VisitorBaseSummarybydate visitorBaseSummarybydate = optionalVisitorBaseSummarybydate.get();
                visitorTrendDetail.setUvCount(visitorBaseSummarybydate.getUv());
            }

            Optional<VisitorTrend> optionalVisitorRevisitbydate = visitorTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("revisit") && f.getTimeScope().equals(statDate)).findAny();
            if (optionalVisitorRevisitbydate.isPresent()) {
                VisitorTrend visitorRevisitbydate = optionalVisitorRevisitbydate.get();
                visitorTrendDetail.setRevisitCount(visitorRevisitbydate.getCount1());

                String lYesterday = yMdFORMAT.get().format(TimeUtils.getCurrentYesterday(statTs));
                Long lYesterdayDistinctCount = 0L;
                Optional<VisitorTrend> optionalVisitorActiveYesterday = visitorTrendList.stream()
                        .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeScope().equalsIgnoreCase(lYesterday)).findAny();
                if (optionalVisitorActiveYesterday.isPresent()) {
                    lYesterdayDistinctCount = optionalVisitorActiveYesterday.get().getCount1();
                }
                Long continuousActiveCount = visitorRevisitbydate.getCount2() == null ? 0
                        : visitorRevisitbydate.getCount2();
                visitorTrendDetail.setSilentCount(
                        lYesterdayDistinctCount == null ? 0 : lYesterdayDistinctCount - continuousActiveCount);
            }

            visitorDetailList.add(visitorTrendDetail);
            tmpTime = tmpTime + DateUtils.MILLIS_PER_DAY;
        } while (tmpTime <= endTime);

        return visitorDetailList;
    }

    @Override
    public GetVisitorBaseTrendResponse getVisitorRevisitAndSilentTrend(
            GetVisitorBaseTrendRequest getVisitorBaseTrendRequest) {
        return getVisitorTrend(getVisitorBaseTrendRequest);
    }

    @Override
    public GetVisitorBaseRemainTrendResponse getVisitorRemainTrend(
            GetVisitorBaseTrendRequest getVisitorBaseTrendRequest) {
        if (DimensionType.day.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            return getVisitorRemainTrendByData(getVisitorBaseTrendRequest);
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            return getVisitorRemainTrendByData(getVisitorBaseTrendRequest);
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            return getVisitorRemainTrendByData(getVisitorBaseTrendRequest);
        }
        return null;
    }

    private GetVisitorBaseRemainTrendResponse getVisitorRemainTrendByData(
            GetVisitorBaseTrendRequest getVisitorBaseTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        List<String> statDates = new ArrayList<String>();
        Timestamp startTime = FilterBuildUtils.transformFilterTime(getVisitorBaseTrendRequest.getStartTime(), true,
                getVisitorBaseTrendRequest.getTimeType());
        Timestamp endTime = FilterBuildUtils.transformFilterTime(getVisitorBaseTrendRequest.getEndTime(), false,
                getVisitorBaseTrendRequest.getTimeType());
        if (DimensionType.day.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            startTime = TimeUtils.getCurrentYesterday(startTime);
            Timestamp tmpTime = startTime;
            do {
                statDates.add(this.yMdFORMAT.get().format(tmpTime));
                tmpTime = new Timestamp(tmpTime.getTime() + DateUtils.MILLIS_PER_DAY);
            } while (tmpTime.getTime() <= endTime.getTime());
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            startTime = new Timestamp(TimeUtils.getGetOneWeekAgoDateByTimestamp(startTime));
            Timestamp tmpTime = startTime;
            do {
                long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(tmpTime);
                if (weekframe[0] < startTime.getTime()) {
                    weekframe[0] = startTime.getTime();
                }
                statDates.add(this.yMdFORMAT.get().format(weekframe[0]));
                tmpTime = new Timestamp(weekframe[1] + DateUtils.MILLIS_PER_DAY);
            } while (tmpTime.getTime() <= endTime.getTime());
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            startTime = new Timestamp(TimeUtils.getCurrentPreviousMonthFirstDay(startTime));
            Timestamp tmpTime = startTime;
            do {
                long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(tmpTime);
                if (monthframe[0] < startTime.getTime()) {
                    monthframe[0] = startTime.getTime();
                }
                statDates.add(this.yMdFORMAT.get().format(monthframe[0]));
                tmpTime = new Timestamp(monthframe[1] + DateUtils.MILLIS_PER_DAY);
            } while (tmpTime.getTime() <= endTime.getTime());
        }

        String where = "";
        where = FilterBuildUtils.buildChannelByAllFilter(getVisitorBaseTrendRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitorBaseTrendRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryByAllFilter(getVisitorBaseTrendRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByAllFilter(getVisitorBaseTrendRequest.getProvince(), paramMap, where);

        String selectSql = "select ";
        int k = 0;
        for (int i = 0; i < statDates.size(); i++) {
            if (i == statDates.size() - 1) {
                selectSql += "(select array('" + statDates.get(i) + "',";
            } else {
                selectSql += "array('" + statDates.get(i) + "',";
            }
            for (int j = 0; j < statDates.size(); j++) {
                if (i == 0) {
                    if (j < statDates.size() - 1) {
                        selectSql += "toString(sum(r" + i + "[" + (j + 1) + "])),";
                    } else {
                        selectSql += "toString(sum(r" + i + "[" + (j + 1) + "]))";
                    }
                } else {
                    if (j < statDates.size() - k) {
                        if (i == statDates.size() - 1) {
                            selectSql += "toString(sum(r" + i + ")),";
                        } else {
                            selectSql += "toString(sum(r" + i + "[" + (j + 1) + "])),";
                        }
                    } else if (j == statDates.size() - 1) {
                        selectSql += "''";
                    } else {
                        selectSql += "'',";
                    }
                }
            }
            if (i == statDates.size() - 1) {
                selectSql += ") as col" + i;
            } else {
                selectSql += ") as col" + i + ",";
            }
            k++;
        }
        selectSql += " from (select countDistinct(distinct_id) r" + (statDates.size() - 1)
                + " from visitor_base_bydate t where is_first_day='false' and stat_date= '"
                + this.yMdFORMAT.get().format(endTime) + "'" + where + ")) as latest_col";
        selectSql += " from (SELECT distinct_id,";
        int m = 0;
        for (int i = 0; i < statDates.size() - 1; i++) {
            selectSql += "retention(";
            for (int j = m; j < statDates.size(); j++) {
                if (DimensionType.day.getValue().equals(getVisitorBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "stat_date='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "stat_date='" + statDates.get(j) + "',";
                    }
                } else if (DimensionType.week.getValue().equals(getVisitorBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "toStartOfWeek(stat_date,1)='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "toStartOfWeek(stat_date,1)='" + statDates.get(j) + "',";
                    }
                } else if (DimensionType.month.getValue().equals(getVisitorBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "toStartOfMonth(stat_date)='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "toStartOfMonth(stat_date)='" + statDates.get(j) + "',";
                    }
                }
            }
            if (i == statDates.size() - 2) {
                selectSql += ") r" + i + "";
            } else {
                selectSql += ") r" + i + ",";
            }
            m++;
        }
        selectSql += " FROM visitor_base_bydate t where stat_date>='" + this.yMdFORMAT.get().format(startTime) + "' "
                + where + " GROUP BY distinct_id)";

        List<VisitorChunrAndRemainModel> visitorChunrAndRemainModelList = clickHouseJdbcTemplate.query(selectSql,
                paramMap, new BeanPropertyRowMapper<VisitorChunrAndRemainModel>(VisitorChunrAndRemainModel.class));
        VisitorChunrAndRemainModel visitorChunrAndRemainModel = null;
        if (visitorChunrAndRemainModelList.size() > 0) {
            visitorChunrAndRemainModel = visitorChunrAndRemainModelList.get(0);
        }
        GetVisitorBaseRemainTrendResponse responseData = new GetVisitorBaseRemainTrendResponse();
        responseData.setData(TrendUtils.getVisitorBaseRemainList(visitorChunrAndRemainModel,
                getVisitorBaseTrendRequest.getTimeType()));
        return responseData;
    }

    @Override
    public GetVisitorBaseChurnTrendResponse getVisitorChurnTrend(
            GetVisitorBaseTrendRequest getVisitorBaseTrendRequest) {
        if (DimensionType.day.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            return getVisitorChurnTrendByData(getVisitorBaseTrendRequest);
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            return getVisitorChurnTrendByData(getVisitorBaseTrendRequest);
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            return getVisitorChurnTrendByData(getVisitorBaseTrendRequest);
        }
        return null;
    }

    /**
     * Gets visitor churn trend by data.
     *
     * @param getVisitorBaseTrendRequest the get visitor base trend request
     * @return the visitor churn trend by data
     */
    public GetVisitorBaseChurnTrendResponse getVisitorChurnTrendByData(
            GetVisitorBaseTrendRequest getVisitorBaseTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        List<String> statDates = new ArrayList<String>();
        Timestamp startTime = FilterBuildUtils.transformFilterTime(getVisitorBaseTrendRequest.getStartTime(), true,
                getVisitorBaseTrendRequest.getTimeType());
        Timestamp endTime = FilterBuildUtils.transformFilterTime(getVisitorBaseTrendRequest.getEndTime(), false,
                getVisitorBaseTrendRequest.getTimeType());
        if (DimensionType.day.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            startTime = TimeUtils.getCurrentYesterday(startTime);
            Timestamp tmpTime = startTime;
            do {
                statDates.add(this.yMdFORMAT.get().format(tmpTime));
                tmpTime = new Timestamp(tmpTime.getTime() + DateUtils.MILLIS_PER_DAY);
            } while (tmpTime.getTime() <= endTime.getTime());
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            startTime = new Timestamp(TimeUtils.getGetOneWeekAgoDateByTimestamp(startTime));
            Timestamp tmpTime = startTime;
            do {
                long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(tmpTime);
                if (weekframe[0] < startTime.getTime()) {
                    weekframe[0] = startTime.getTime();
                }
                statDates.add(this.yMdFORMAT.get().format(weekframe[0]));
                tmpTime = new Timestamp(weekframe[1] + DateUtils.MILLIS_PER_DAY);
            } while (tmpTime.getTime() <= endTime.getTime());
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getVisitorBaseTrendRequest.getTimeType())) {
            startTime = new Timestamp(TimeUtils.getCurrentPreviousMonthFirstDay(startTime));
            Timestamp tmpTime = startTime;
            do {
                long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(tmpTime);
                if (monthframe[0] < startTime.getTime()) {
                    monthframe[0] = startTime.getTime();
                }
                statDates.add(this.yMdFORMAT.get().format(monthframe[0]));
                tmpTime = new Timestamp(monthframe[1] + DateUtils.MILLIS_PER_DAY);
            } while (tmpTime.getTime() <= endTime.getTime());
        }

        String where = "";
        where = FilterBuildUtils.buildChannelByAllFilter(getVisitorBaseTrendRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getVisitorBaseTrendRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryByAllFilter(getVisitorBaseTrendRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByAllFilter(getVisitorBaseTrendRequest.getProvince(), paramMap, where);

        String selectSql = "select ";
        int k = 0;
        for (int i = 0; i < statDates.size(); i++) {
            if (i == statDates.size() - 1) {
                selectSql += "(select array('" + statDates.get(i) + "',";
            } else {
                selectSql += "array('" + statDates.get(i) + "',";
            }
            for (int j = 0; j < statDates.size(); j++) {
                if (i == 0) {
                    if (j < statDates.size() - 1) {
                        if (j == 0) {
                            selectSql += "toString(sum(r" + i + "[" + (j + 1) + "])),";
                        } else {
                            selectSql += "toString(sum(if(";
                            for (int v = 0; v < j + 1; v++) {
                                selectSql += "r" + i + "[" + (v + 1) + "]+";
                            }
                            selectSql += "=1,1,0))),";
                        }

                    } else {
                        selectSql += "toString(sum(if(";
                        for (int v = 0; v < j + 1; v++) {
                            selectSql += "r" + i + "[" + (v + 1) + "]+";
                        }
                        selectSql += "=1,1,0)))";
                    }
                } else {
                    if (j < statDates.size() - k) {
                        if (i == statDates.size() - 1) {
                            selectSql += "toString(sum(r" + i + ")),";
                        } else {
                            if (j == 0) {
                                selectSql += "toString(sum(r" + i + "[" + (j + 1) + "])),";
                            } else {
                                selectSql += "toString(sum(if(";
                                for (int v = 0; v < j + 1; v++) {
                                    selectSql += "r" + i + "[" + (v + 1) + "]+";
                                }
                                selectSql += "=1,1,0))),";
                            }
                        }

                    } else if (j == statDates.size() - 1) {
                        selectSql += "''";
                    } else {
                        selectSql += "'',";
                    }
                }
            }
            if (i == statDates.size() - 1) {
                selectSql += ") as col" + i;
            } else {
                selectSql += ") as col" + i + ",";
            }
            k++;
        }
        selectSql += " from (select countDistinct(distinct_id) r" + (statDates.size() - 1)
                + " from visitor_base_bydate t where is_first_day='false' and stat_date= '"
                + this.yMdFORMAT.get().format(endTime) + "'" + where + ")) as latest_col";
        selectSql += " from (SELECT distinct_id,";
        int m = 0;
        for (int i = 0; i < statDates.size() - 1; i++) {
            selectSql += "retention(";
            for (int j = m; j < statDates.size(); j++) {
                if (DimensionType.day.getValue().equals(getVisitorBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "stat_date='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "stat_date='" + statDates.get(j) + "',";
                    }
                } else if (DimensionType.week.getValue().equals(getVisitorBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "toStartOfWeek(stat_date,1)='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "toStartOfWeek(stat_date,1)='" + statDates.get(j) + "',";
                    }
                } else if (DimensionType.month.getValue().equals(getVisitorBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "toStartOfMonth(stat_date)='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "toStartOfMonth(stat_date)='" + statDates.get(j) + "',";
                    }
                }
            }
            if (i == statDates.size() - 2) {
                selectSql += ") r" + i + "";
            } else {
                selectSql += ") r" + i + ",";
            }
            m++;
        }
        selectSql += " FROM visitor_base_bydate t where stat_date>='" + this.yMdFORMAT.get().format(startTime) + "' "
                + where + " GROUP BY distinct_id)";
        selectSql = selectSql.replaceAll("\\+=", "=");
        List<VisitorChunrAndRemainModel> visitorChunrAndRemainModelList = clickHouseJdbcTemplate.query(selectSql,
                paramMap, new BeanPropertyRowMapper<VisitorChunrAndRemainModel>(VisitorChunrAndRemainModel.class));
        VisitorChunrAndRemainModel visitorChunrAndRemainModel = null;
        if (visitorChunrAndRemainModelList.size() > 0) {
            visitorChunrAndRemainModel = visitorChunrAndRemainModelList.get(0);
        }
        GetVisitorBaseChurnTrendResponse responseData = new GetVisitorBaseChurnTrendResponse();
        responseData.setData(TrendUtils.getVisitorBaseChurnList(visitorChunrAndRemainModel,
                getVisitorBaseTrendRequest.getTimeType()));
        return responseData;
    }

    @Override
    public Timestamp getProjectNameStartStatDate() {

        Timestamp now = TimeUtils.getToday();

        Timestamp startStatDate = now;

        try {
            MapSqlParameterSource paramMap = new MapSqlParameterSource();
            paramMap.addValue("project", this.clklogApiSetting.getProjectName());

            startStatDate = clickHouseJdbcTemplate.queryForObject(
                    "select min(stat_date) from flow_trend_bydate where project_name=:project ", paramMap,
                    Timestamp.class);
            if (startStatDate == null) {
                startStatDate = now;
            }

        } catch (Exception ex) {
            logger.error("getProjectNameStartStatDate error," + ex.getMessage());
        }

        return startStatDate;
    }

    private FlowSummary getFlowByTimeframe(GetFlowRequest getFlowRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv, sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from flow_trend_bydate t";

        BaseSummaryRequest request = getFlowRequest;

        String summaryWhere = buildSummaryWhere(request, paramMap);

        if (StringUtils.isNotBlank(summaryWhere)) {
            getListSql += " where " + summaryWhere.substring(4);
        }

        FlowSummarybydate flowSummaryList = clickHouseJdbcTemplate.queryForObject(getListSql, paramMap,
                new BeanPropertyRowMapper<FlowSummarybydate>(FlowSummarybydate.class));

        FlowSummary flowSummary = assemblyFlowSummary(flowSummaryList);

        flowSummary.setStatTime(paramMap.getValue("starttime") + " - " + paramMap.getValue("endtime"));
        return flowSummary;
    }

    private FlowSummary getTodayFlowPrediction(FlowSummary current, GetFlowRequest getFlowRequest) throws IOException {
        FlowSummary flowSummary = null;
        Timestamp today = TimeUtils.getToday();

        if (DimensionType.day.getValue().equalsIgnoreCase(getFlowRequest.getTimeType())
                && (today.getTime() == getFlowRequest.getStartTime().getTime())
                && today.getTime() == getFlowRequest.getEndTime().getTime()
                || (getFlowRequest.getStartTime() == null && getFlowRequest.getEndTime() == null)) {

            int statDateCount = 0;
            if (constsDataHolder.getHtProjectStatDateCount().containsKey(getFlowRequest.getProjectName())) {
                statDateCount = constsDataHolder.getHtProjectStatDateCount().get(getFlowRequest.getProjectName());
            }

            if (statDateCount > 0 && statDateCount <= 7) {
                List<String> statDateList = new ArrayList<>();
                for (int i = 1; i <= statDateCount; i++) {
                    Timestamp ts = new Timestamp(today.getTime() - DateUtils.MILLIS_PER_DAY * i);
                    statDateList.add(this.yMdFORMAT.get().format(ts));
                }
                // 所有日期
                PredictionAvg predictionAvg = getPredictionAvg(getFlowRequest, statDateList);

                flowSummary = new FlowSummary();
                flowSummary.setStatTime(current.getStatTime());
                Float predictionPv = 0F;
                if (predictionAvg.getAvgPvBefore() > 0) {
                    predictionPv = current.getPv()
                            * (1 + predictionAvg.getAvgPvAfter() / predictionAvg.getAvgPvBefore());
                }
                flowSummary.setPv(predictionPv.longValue());

                Float predictionUv = 0F;
                if (predictionAvg.getAvgUvBefore() > 0) {
                    predictionUv = current.getUv()
                            * (1 + predictionAvg.getAvgUvAfter() / predictionAvg.getAvgUvBefore());
                }
                flowSummary.setUv(predictionUv.longValue());

                Float predictionIpCount = 0F;
                if (predictionAvg.getAvgIpCountBefore() > 0) {
                    predictionIpCount = current.getIpCount()
                            * (1 + predictionAvg.getAvgIpCountAfter() / predictionAvg.getAvgIpCountBefore());
                }
                flowSummary.setIpCount(predictionIpCount.longValue());
                Float predictionVisitCount = 0F;
                if (predictionAvg.getAvgVisitCountBefore() > 0) {
                    predictionVisitCount = current.getVisitCount()
                            * (1 + predictionAvg.getAvgVisitCountAfter() / predictionAvg.getAvgVisitCountBefore());
                }
                flowSummary.setVisitCount(predictionVisitCount.longValue());
                if (predictionVisitCount > 0) {
                    float avgPv = predictionPv * 1.0f / predictionVisitCount;
                    flowSummary.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
                }
            } else if (statDateCount > 7 && statDateCount <= 28) {
                List<String> statDateSameWeekdayList = new ArrayList<>();
                List<String> otherStatDateList = new ArrayList<>();
                for (int i = 1; i <= statDateCount; i++) {

                    Timestamp ts = new Timestamp(today.getTime() - DateUtils.MILLIS_PER_DAY * i);
                    if (i % 7 == 0) {
                        statDateSameWeekdayList.add(this.yMdFORMAT.get().format(ts));
                    } else {
                        otherStatDateList.add(this.yMdFORMAT.get().format(ts));
                    }
                }
                PredictionAvg predictionAvgForSameWeekday = getPredictionAvg(getFlowRequest,
                        statDateSameWeekdayList);
                PredictionAvg predictionAvgForOther = getPredictionAvg(getFlowRequest, otherStatDateList);

                flowSummary = new FlowSummary();
                flowSummary.setStatTime(current.getStatTime());

                /* 预测 Pv */
                float avgPvPercentForSameWeekday = 0f;
                if (predictionAvgForSameWeekday.getAvgPvBefore() > 0) {
                    avgPvPercentForSameWeekday = predictionAvgForSameWeekday.getAvgPvAfter() / predictionAvgForSameWeekday.getAvgPvBefore();
                }
                float avgPvPercentForOther = 0f;
                if (predictionAvgForOther.getAvgPvBefore() > 0) {
                    avgPvPercentForOther = predictionAvgForOther.getAvgPvAfter() / predictionAvgForOther.getAvgPvBefore();
                }
                Float predictionPv = current.getPv() * (1
                        + avgPvPercentForSameWeekday
                        * 0.7f
                        + avgPvPercentForOther * 0.3f);
                flowSummary.setPv(predictionPv.longValue());

                /* 预测 Uv */
                float avgUvPercentForSameWeekday = 0f;
                if (predictionAvgForSameWeekday.getAvgUvBefore() > 0) {
                    avgUvPercentForSameWeekday = predictionAvgForSameWeekday.getAvgUvAfter() / predictionAvgForSameWeekday.getAvgUvBefore();
                }
                float avgUvPercentForOther = 0f;
                if (predictionAvgForOther.getAvgUvBefore() > 0) {
                    avgUvPercentForOther = predictionAvgForOther.getAvgUvAfter() / predictionAvgForOther.getAvgUvBefore();
                }

                Float predictionUv = current.getUv() * (1
                        + avgUvPercentForSameWeekday
                        * 0.7f
                        + avgUvPercentForOther * 0.3f);
                flowSummary.setUv(predictionUv.longValue());

                /* 预测 Ip */
                float avgIpCountPercentForSameWeekday = 0f;
                if (predictionAvgForSameWeekday.getAvgIpCountBefore() > 0) {
                    avgIpCountPercentForSameWeekday = predictionAvgForSameWeekday.getAvgIpCountAfter() / predictionAvgForSameWeekday.getAvgIpCountBefore();
                }
                float avgIpCountPercentForOther = 0f;
                if (predictionAvgForOther.getAvgIpCountBefore() > 0) {
                    avgIpCountPercentForOther = predictionAvgForOther.getAvgIpCountAfter() / predictionAvgForOther.getAvgIpCountBefore();
                }

                Float predictionIpCount = current.getIpCount() * (1
                        + avgIpCountPercentForSameWeekday * 0.7f
                        + avgIpCountPercentForOther
                        * 0.3f);
                flowSummary.setIpCount(predictionIpCount.longValue());

                /* 预测 visitCount */
                float avgVisitCountPercentForSameWeekday = 0f;
                if (predictionAvgForSameWeekday.getAvgVisitCountBefore() > 0) {
                    avgVisitCountPercentForSameWeekday = predictionAvgForSameWeekday.getAvgVisitCountAfter() / predictionAvgForSameWeekday.getAvgVisitCountBefore();
                }
                float avgVisitCountPercentForOther = 0f;
                if (predictionAvgForOther.getAvgVisitCountBefore() > 0) {
                    avgVisitCountPercentForOther = predictionAvgForOther.getAvgVisitCountAfter() / predictionAvgForOther.getAvgVisitCountBefore();
                }

                Float predictionVisitCount = current.getVisitCount() * (1
                        + avgVisitCountPercentForSameWeekday * 0.7f
                        + avgVisitCountPercentForOther * 0.3f);
                flowSummary.setVisitCount(predictionVisitCount.longValue());
                if (predictionVisitCount > 0) {
                    float avgPv = predictionPv * 1.0f / predictionVisitCount;
                    flowSummary.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
                }
            } else if (statDateCount > 28) {
                List<String> statDateList = new ArrayList<>();
                int end = statDateCount / 7;
                if (end >= 48) {
                    end = 48;
                }

                for (int i = 1; i <= end; i++) {
                    Timestamp ts = new Timestamp(today.getTime() - DateUtils.MILLIS_PER_DAY * i * 7);
                    statDateList.add(this.yMdFORMAT.get().format(ts));
                }
                PredictionAvg predictionAvg = getPredictionAvg(getFlowRequest, statDateList);

                flowSummary = new FlowSummary();
                flowSummary.setStatTime(current.getStatTime());
                Float predictionPv = 0F;
                if (predictionAvg.getAvgPvBefore() > 0) {
                    predictionPv = current.getPv()
                            * (1 + predictionAvg.getAvgPvAfter() / predictionAvg.getAvgPvBefore());
                }
                flowSummary.setPv(predictionPv.longValue());

                Float predictionUv = 0F;
                if (predictionAvg.getAvgUvBefore() > 0) {
                    predictionUv = current.getUv()
                            * (1 + predictionAvg.getAvgUvAfter() / predictionAvg.getAvgUvBefore());
                }
                flowSummary.setUv(predictionUv.longValue());

                Float predictionIpCount = 0F;
                if (predictionAvg.getAvgIpCountBefore() > 0) {
                    predictionIpCount = current.getIpCount()
                            * (1 + predictionAvg.getAvgIpCountAfter() / predictionAvg.getAvgIpCountBefore());
                }
                flowSummary.setIpCount(predictionIpCount.longValue());
                Float predictionVisitCount = 0F;
                if (predictionAvg.getAvgVisitCountBefore() > 0) {
                    predictionVisitCount = current.getVisitCount()
                            * (1 + predictionAvg.getAvgVisitCountAfter() / predictionAvg.getAvgVisitCountBefore());
                }
                flowSummary.setVisitCount(predictionVisitCount.longValue());
                if (predictionVisitCount > 0) {
                    float avgPv = predictionPv * 1.0f / predictionVisitCount;
                    flowSummary.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
                }
            }
        }
        return flowSummary;
    }

    private PredictionAvg getPredictionAvg(GetFlowRequest getFlowRequest, List<String> statDateList) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        paramMap.addValue("country", "all");
        paramMap.addValue("province", "all");
        paramMap.addValue("is_first_day", "all");
        List<String> channelList = FilterBuildUtils.transChannelFilter(getFlowRequest.getChannel());
        paramMap.addValue("lib", channelList);
        String projectName = getFlowRequest.getProjectName();
        if (StringUtils.isBlank(projectName)) {
            projectName = clklogApiSetting.getProjectName();
        }
        paramMap.addValue("project", projectName);
        Timestamp now = new Timestamp(System.currentTimeMillis());
        paramMap.addValue("stat_date", statDateList);
        paramMap.addValue("stat_hour", this.hFORMAT.get().format(now));

        PredictionAvg predictionAvg = clickHouseJdbcTemplate.queryForObject(trendPredictionForInDatesSql, paramMap,
                new BeanPropertyRowMapper<PredictionAvg>(PredictionAvg.class));

        return predictionAvg;
    }

    private List<FlowDetail> getFlowTrendByHour(MapSqlParameterSource paramMap, FlowDetail totalFlowDetail,
                                                String where) {
        List<FlowDetail> flowDetailList = new ArrayList<>();

        String getHourListSql = "select stat_hour,sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv, sum(new_uv) as new_uv,sum(visit_time) as visit_time,sum(bounce_count) as bounce_count,max(lib) as lib from flow_trend_byhour t where "
                + where.substring(4) + " group by stat_hour order by stat_hour";
        List<FlowTrendbyhour> flowTrendbyhourList = clickHouseJdbcTemplate.query(getHourListSql, paramMap,
                new BeanPropertyRowMapper<FlowTrendbyhour>(FlowTrendbyhour.class));

        for (int i = 0; i < 24; i++) {
            String hour = String.valueOf(100 + i).substring(1);
            FlowDetail flowDetail = new FlowDetail();
            flowDetail.setStatTime(hour);
            Optional<FlowTrendbyhour> opFlowTrendbyhour = flowTrendbyhourList.stream()
                    .filter(f -> f.getStatHour().equalsIgnoreCase(hour)).findAny();
            if (opFlowTrendbyhour.isPresent()) {
                FlowTrendbyhour flowTrendbyhour = opFlowTrendbyhour.get();
                flowDetail.setVisitTime(flowTrendbyhour.getVisitTime());
                flowDetail.setPv(flowTrendbyhour.getPv());
                flowDetail.setIpCount(flowTrendbyhour.getIpCount());
                flowDetail.setVisitCount(flowTrendbyhour.getVisitCount());
                flowDetail.setUv(flowTrendbyhour.getUv());
                flowDetail.setNewUv(flowTrendbyhour.getNewUv());
                flowDetail.setChannel(getLibTypeName(flowTrendbyhour.getLib()));
                flowDetail.setAvgPv(0);
                flowDetail.setAvgVisitTime(0);
                flowDetail.setBounceRate(0);
                flowDetail.setNewUvRate(0.0f);
                flowDetail.setPvRate(0.0f);

                if (flowDetail.getVisitCount() > 0) {
                    float avgPv = flowTrendbyhour.getPv() * 1.0f / flowTrendbyhour.getVisitCount();
                    flowDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

                    float avgVisitTime = flowTrendbyhour.getVisitTime() * 1.0f / flowTrendbyhour.getVisitCount();
                    flowDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                    float bounceRate = flowTrendbyhour.getBounceCount() * 1.0f / flowTrendbyhour.getVisitCount();
                    flowDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
                }
                if (flowDetail.getUv() > 0) {
                    float newUvRate = flowTrendbyhour.getNewUv() * 1.0f / flowTrendbyhour.getUv();
                    flowDetail.setNewUvRate(Float.parseFloat(decimalFormat.get().format(newUvRate)));
                }
                if (totalFlowDetail != null && totalFlowDetail.getPv() > 0) {
                    float pvRate = flowTrendbyhour.getPv() * 1.0f / totalFlowDetail.getPv();
                    flowDetail.setPvRate(Float.parseFloat(decimalFormat.get().format(pvRate)));
                }
            }
            flowDetailList.add(flowDetail);
        }
        return flowDetailList;
    }

    private List<FlowDetail> getFlowTrendByDate(List<FlowTrendbydate> flowTrendbydateList, FlowDetail totalFlowDetail,
                                                Timestamp startTime, Timestamp endTime) {
        List<FlowDetail> flowDetailList = new ArrayList<>();

        Timestamp tmpTime = startTime;

        do {
            FlowDetail flowDetail = new FlowDetail();
            flowDetail.setStatTime(this.yMdFORMAT.get().format(tmpTime));
            Timestamp statDate = tmpTime;

            Optional<FlowTrendbydate> optionalFlowTrendbydate = flowTrendbydateList.stream()
                    .filter(f -> f.getStatDate().equals(statDate)).findAny();
            if (optionalFlowTrendbydate.isPresent()) {
                FlowTrendbydate flowTrendbydate = optionalFlowTrendbydate.get();
                flowDetail.setVisitTime(flowTrendbydate.getVisitTime());
                flowDetail.setPv(flowTrendbydate.getPv());
                flowDetail.setIpCount(flowTrendbydate.getIpCount());
                flowDetail.setVisitCount(flowTrendbydate.getVisitCount());
                flowDetail.setUv(flowTrendbydate.getUv());
                flowDetail.setNewUv(flowTrendbydate.getNewUv());
                flowDetail.setChannel(getLibTypeName(flowTrendbydate.getLib()));
                flowDetail.setAvgPv(0);
                flowDetail.setAvgVisitTime(0);
                flowDetail.setBounceRate(0);
                flowDetail.setNewUvRate(0.0f);
                flowDetail.setPvRate(0.0f);
                if (flowDetail.getVisitCount() > 0) {

                    float avgPv = flowTrendbydate.getPv() * 1.0f / flowTrendbydate.getVisitCount();
                    flowDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

                    float avgVisitTime = flowTrendbydate.getVisitTime() * 1.0f / flowTrendbydate.getVisitCount();
                    flowDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                    float bounceRate = flowTrendbydate.getBounceCount() * 1.0f / flowTrendbydate.getVisitCount();
                    flowDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
                }
                if (flowDetail.getUv() > 0) {
                    float newUvRate = flowTrendbydate.getNewUv() * 1.0f / flowTrendbydate.getUv();
                    flowDetail.setNewUvRate(Float.parseFloat(decimalFormat.get().format(newUvRate)));
                }
                if (totalFlowDetail != null && totalFlowDetail.getPv() > 0) {
                    float pvRate = flowTrendbydate.getPv() * 1.0f / totalFlowDetail.getPv();
                    flowDetail.setPvRate(Float.parseFloat(decimalFormat.get().format(pvRate)));
                }
            }
            flowDetailList.add(flowDetail);
            tmpTime = new Timestamp(tmpTime.getTime() + DateUtils.MILLIS_PER_DAY);
        } while (tmpTime.getTime() <= endTime.getTime());
        return flowDetailList;
    }

    private List<FlowDetail> getFlowTrendByWeek(List<FlowTrendbydate> flowTrendbydateList, FlowDetail totalFlowDetail,
                                                Timestamp startTime, Timestamp endTime) {
        List<FlowDetail> flowDetailList = new ArrayList<>();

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

            FlowDetail weekFlowDetail = new FlowDetail();
            String statTime = this.yMdFORMAT.get().format(new Timestamp(weekframe[0]));
            if (weekframe[1] != weekframe[0]) {
                statTime += " ~ " + this.yMdFORMAT.get().format(new Timestamp(weekframe[1]));
            }
            weekFlowDetail.setStatTime(statTime);
            weekFlowDetail.setAvgPv(0);
            weekFlowDetail.setAvgVisitTime(0);
            weekFlowDetail.setBounceRate(0);
            weekFlowDetail.setNewUvRate(0.0f);
            weekFlowDetail.setPvRate(0.0f);
            int totalVisitTime = 0;
            int totalBounceCount = 0;

            for (int i = j; i < flowTrendbydateList.size(); i++) {
                FlowTrendbydate flowTrendbydate = flowTrendbydateList.get(i);
                Timestamp statDate = flowTrendbydate.getStatDate();
                long lStatDate = statDate.getTime();
                if (lStatDate >= weekframe[0] && lStatDate <= weekframe[1]) {
                    weekFlowDetail.setPv(weekFlowDetail.getPv() + flowTrendbydate.getPv());
                    weekFlowDetail.setIpCount(weekFlowDetail.getIpCount() + flowTrendbydate.getIpCount());
                    weekFlowDetail.setVisitCount(weekFlowDetail.getVisitCount() + flowTrendbydate.getVisitCount());
                    weekFlowDetail.setUv(weekFlowDetail.getUv() + flowTrendbydate.getUv());
                    weekFlowDetail.setNewUv(weekFlowDetail.getNewUv() + flowTrendbydate.getNewUv());
                    weekFlowDetail.setChannel(getLibTypeName(flowTrendbydate.getLib()));
                    weekFlowDetail.setVisitTime(weekFlowDetail.getVisitTime() + flowTrendbydate.getVisitTime());
                    totalVisitTime += flowTrendbydate.getVisitTime();
                    totalBounceCount += flowTrendbydate.getBounceCount();
                    j++;
                }
                if (lStatDate > weekframe[1]) {
                    break;
                }
            }

            if (weekFlowDetail.getVisitCount() > 0) {
                float avgPv = weekFlowDetail.getPv() * 1.0f / weekFlowDetail.getVisitCount();
                weekFlowDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

                float avgVisitTime = totalVisitTime * 1.0f / weekFlowDetail.getVisitCount();
                weekFlowDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                float bounceRate = totalBounceCount * 1.0f / weekFlowDetail.getVisitCount();
                weekFlowDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
            }
            if (weekFlowDetail.getUv() > 0) {
                float newUvRate = weekFlowDetail.getNewUv() * 1.0f / weekFlowDetail.getUv();
                weekFlowDetail.setNewUvRate(Float.parseFloat(decimalFormat.get().format(newUvRate)));
            }
            if (totalFlowDetail != null && totalFlowDetail.getPv() > 0) {
                float pvRate = weekFlowDetail.getPv() * 1.0f / totalFlowDetail.getPv();
                weekFlowDetail.setPvRate(Float.parseFloat(decimalFormat.get().format(pvRate)));
            }
            flowDetailList.add(weekFlowDetail);
            tmpTime = new Timestamp(weekframe[1] + DateUtils.MILLIS_PER_DAY);
        } while (tmpTime.getTime() <= endTime.getTime());
        return flowDetailList;
    }

    private List<FlowDetail> getFlowTrendByMonth(List<FlowTrendbydate> flowTrendbydateList, FlowDetail totalFlowDetail,
                                                 Timestamp startTime, Timestamp endTime) {
        List<FlowDetail> flowDetailList = new ArrayList<>();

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

            FlowDetail monthlowDetail = new FlowDetail();
            String statTime = this.yMdFORMAT.get().format(new Timestamp(monthframe[0]));
            if (monthframe[1] != monthframe[0]) {
                statTime += " ~ " + this.yMdFORMAT.get().format(new Timestamp(monthframe[1]));
            }
            monthlowDetail.setStatTime(statTime);
            monthlowDetail.setAvgPv(0);
            monthlowDetail.setAvgVisitTime(0);
            monthlowDetail.setBounceRate(0);
            monthlowDetail.setNewUvRate(0.0f);
            monthlowDetail.setPvRate(0.0f);
            int totalVisitTime = 0;
            int totalBounceCount = 0;

            for (int i = j; i < flowTrendbydateList.size(); i++) {
                FlowTrendbydate flowTrendbydate = flowTrendbydateList.get(i);
                Timestamp statDate = flowTrendbydate.getStatDate();
                long lStatDate = statDate.getTime();
                if (lStatDate >= monthframe[0] && lStatDate <= monthframe[1]) {
                    monthlowDetail.setPv(monthlowDetail.getPv() + flowTrendbydate.getPv());
                    monthlowDetail.setIpCount(monthlowDetail.getIpCount() + flowTrendbydate.getIpCount());
                    monthlowDetail.setVisitCount(monthlowDetail.getVisitCount() + flowTrendbydate.getVisitCount());
                    monthlowDetail.setUv(monthlowDetail.getUv() + flowTrendbydate.getUv());
                    monthlowDetail.setNewUv(monthlowDetail.getNewUv() + flowTrendbydate.getNewUv());
                    monthlowDetail.setChannel(getLibTypeName(flowTrendbydate.getLib()));
                    monthlowDetail.setVisitTime(monthlowDetail.getVisitTime() + flowTrendbydate.getVisitTime());
                    totalVisitTime += flowTrendbydate.getVisitTime();
                    totalBounceCount += flowTrendbydate.getBounceCount();
                    j++;
                }
                if (lStatDate > monthframe[1]) {
                    break;
                }
            }

            if (monthlowDetail.getVisitCount() > 0) {
                float avgPv = monthlowDetail.getPv() * 1.0f / monthlowDetail.getVisitCount();
                monthlowDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

                float avgVisitTime = totalVisitTime * 1.0f / monthlowDetail.getVisitCount();
                monthlowDetail.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                float bounceRate = totalBounceCount * 1.0f / monthlowDetail.getVisitCount();
                monthlowDetail.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
            }
            if (monthlowDetail.getUv() > 0) {
                float newUvRate = monthlowDetail.getNewUv() * 1.0f / monthlowDetail.getUv();
                monthlowDetail.setNewUvRate(Float.parseFloat(decimalFormat.get().format(newUvRate)));
            }
            if (totalFlowDetail != null && totalFlowDetail.getPv() > 0) {
                float pvRate = monthlowDetail.getPv() * 1.0f / totalFlowDetail.getPv();
                monthlowDetail.setPvRate(Float.parseFloat(decimalFormat.get().format(pvRate)));
            }
            flowDetailList.add(monthlowDetail);
            tmpTime = new Timestamp(monthframe[1] + DateUtils.MILLIS_PER_DAY);
        } while (tmpTime.getTime() <= endTime.getTime());
        return flowDetailList;
    }

    private String buildSummaryWhere(BaseSummaryRequest baseSummaryRequest, MapSqlParameterSource paramMap) {
        return buildSummaryWhere(baseSummaryRequest, paramMap, true, true);
    }

    private String buildSummaryWhere(BaseSummaryRequest baseSummaryRequest, MapSqlParameterSource paramMap,
                                     boolean needFilterVisitorType) {
        return buildSummaryWhere(baseSummaryRequest, paramMap, needFilterVisitorType, true);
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

    private String buildInterSearchWordSummaryWhere(BaseSummaryRequest baseSummaryRequest, MapSqlParameterSource paramMap) {
        String where = "";
        where = FilterBuildUtils.buildChannelByAllFilter(baseSummaryRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(baseSummaryRequest.getStartTime(), paramMap, where,
                baseSummaryRequest.getTimeType());
        where = FilterBuildUtils.buildStatDateEndFilter(baseSummaryRequest.getEndTime(), paramMap, where,
                baseSummaryRequest.getTimeType());
        where = FilterBuildUtils.buildProjectNameFilter(baseSummaryRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildChannelByAllFilter(new ArrayList<>(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByAllFilter(new ArrayList<>(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeByAllFilter("", paramMap, where);

        return where;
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

    private FlowSummary assemblyFlowSummary(FlowSummarybydate flowSummarybydate) {
        FlowSummary flowSummary = new FlowSummary();
        flowSummary.setPv(flowSummarybydate.getPv());
        flowSummary.setIpCount(flowSummarybydate.getIpCount());
        flowSummary.setVisitCount(flowSummarybydate.getVisitCount());
        flowSummary.setUv(flowSummarybydate.getUv());
        flowSummary.setAvgPv(0F);
        flowSummary.setAvgVisitTime(0F);
        flowSummary.setBounceRate(0F);
        flowSummary.setChannel(flowSummarybydate.getLib());
        if (flowSummarybydate.getVisitCount() > 0) {
            float avgPv = flowSummarybydate.getPv() * 1.0f / flowSummarybydate.getVisitCount();
            flowSummary.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

            float avgVisitTime = flowSummarybydate.getVisitTime() * 1.0f / flowSummarybydate.getVisitCount();
            flowSummary.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

            float bounceRate = flowSummarybydate.getBounceCount() * 1.0f / flowSummarybydate.getVisitCount();
            flowSummary.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
        }
        return flowSummary;
    }

    private FlowSummary assemblyFlowSummary(VisitorSummarybydate visitorSummarybydate) {
        FlowSummary flowSummary = new FlowSummary();
        flowSummary.setPv(visitorSummarybydate.getPv());
        flowSummary.setIpCount(visitorSummarybydate.getIpCount());
        flowSummary.setVisitCount(visitorSummarybydate.getVisitCount());
        flowSummary.setUv(visitorSummarybydate.getUv());
        flowSummary.setAvgPv(0F);
        flowSummary.setAvgVisitTime(0F);
        flowSummary.setBounceRate(0F);
        flowSummary.setChannel(visitorSummarybydate.getLib());
        if (visitorSummarybydate.getVisitCount() > 0) {
            float avgPv = visitorSummarybydate.getPv() * 1.0f / visitorSummarybydate.getVisitCount();
            flowSummary.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

            float avgVisitTime = visitorSummarybydate.getVisitTime() * 1.0f / visitorSummarybydate.getVisitCount();
            flowSummary.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

            float bounceRate = visitorSummarybydate.getBounceCount() * 1.0f / visitorSummarybydate.getVisitCount();
            flowSummary.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
        }
        return flowSummary;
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

    private TimeFrame getPreviousTimeframe(Timestamp startTime, String timeType) {

        Timestamp start = FilterBuildUtils.transformFilterTime(startTime, true, timeType);
        start = new Timestamp(start.getTime() - DateUtils.MILLIS_PER_DAY);
        Timestamp end = null;
        if (DimensionType.day.getValue().equalsIgnoreCase(timeType)) {
            end = start;
        } else if (DimensionType.week.getValue().equalsIgnoreCase(timeType)) {
            long[] prev = TimeUtils.getCurrentWeekTimeFrame(start);
            start = new Timestamp(prev[0]);
            end = new Timestamp(prev[1]);
        } else if (DimensionType.month.getValue().equalsIgnoreCase(timeType)) {
            long[] prev = TimeUtils.getCurrentMonthTimeFrame(start);
            start = new Timestamp(prev[0]);
            end = new Timestamp(prev[1]);
        } else if ("year".equalsIgnoreCase(timeType)) {
            long[] prev = TimeUtils.getCurrentYearTimeFrame(start);
            start = new Timestamp(prev[0]);
            end = new Timestamp(prev[1]);
        }

        TimeFrame timeFrame = new TimeFrame();
        timeFrame.setStartTime(start);
        timeFrame.setEndTime(end);

        return timeFrame;
    }

    private TimeFrame getSamePeriodTimeframe(Timestamp startTime, String timeType) {
        TimeFrame timeFrame = null;
        Timestamp start = FilterBuildUtils.transformFilterTime(startTime, true, timeType);
        Timestamp end = null;
        if (DimensionType.day.getValue().equalsIgnoreCase(timeType)) {
            start = new Timestamp(start.getTime() - DateUtils.MILLIS_PER_DAY * 7);
            end = start;
        } else if (DimensionType.month.getValue().equalsIgnoreCase(timeType)) {
            Calendar month = Calendar.getInstance();
            month.setTime(start);
            Calendar first = Calendar.getInstance();
            first.set(Calendar.YEAR, month.get(Calendar.YEAR) - 1);
            first.set(Calendar.MONTH, month.get(Calendar.MONTH));
            first.set(Calendar.DATE, 1);
            first.set(Calendar.HOUR_OF_DAY, 0);
            first.set(Calendar.MINUTE, 0);
            first.set(Calendar.SECOND, 0);
            first.set(Calendar.MILLISECOND, 0);
            long[] prev = TimeUtils.getCurrentMonthTimeFrame(new Timestamp(first.getTimeInMillis()));
            start = new Timestamp(prev[0]);
            end = new Timestamp(prev[1]);
        }
        if (end != null) {
            timeFrame = new TimeFrame();
            timeFrame.setStartTime(start);
            timeFrame.setEndTime(end);
        }
        return timeFrame;
    }

    private String isFirstDayToConvert(String isFirstDay) {
        if ("true".equalsIgnoreCase(isFirstDay)) {
            return "新访客";
        } else if ("false".equalsIgnoreCase(isFirstDay)) {
            return "老访客";
        } else if ("all".equalsIgnoreCase(isFirstDay)) {
            return "全部";
        } else {
            return isFirstDay;
        }
    }

    @Scheduled(fixedDelay = 30000)
    @Override
    public void loadUrlRule() {
        try {
            FilterBuildUtils.setLibTypeMap(clklogApiSetting.getLibTypeMap());
            String projectSettingContent = queueRedisTemplate.opsForValue().get(redisConstsConfig.getProjectSettingKey());
            if (StringUtils.isNotBlank(projectSettingContent)) {
                HashMap<String, ProjectSetting> projectSettingHashMap = objectMapper.readValue(projectSettingContent,
                        htProjectSettingTypeReference);
                constsDataHolder.getHtProjectSetting().putAll(projectSettingHashMap);
            }
        } catch (Exception ex) {
            logger.error("load ProjectSetting err", ex);
        }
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

    @Scheduled(fixedDelay = 60000)
    @Override
    public void loadChannelList() {
        try {
            long sinceTimestamp = 1704038400000L;

            String latestTime = queueRedisTemplate.opsForValue().get(redisConstsConfig.getLatestTimeOfCacheChannelKey());
            if (StringUtils.isNotBlank(latestTime)) {
                sinceTimestamp = Long.parseLong(latestTime);
            }

            // 获取自上次缓存以来的项目渠道情况
            MapSqlParameterSource paramMap = new MapSqlParameterSource();
            String getListSql = "select project_name, arrayStringConcat(groupUniqArray(lib),',') as libs from flow_trend_bydate t";
            String where = "";
            where = FilterBuildUtils.buildStatDateStartFilter(new Timestamp(sinceTimestamp - DateUtils.MILLIS_PER_DAY), paramMap, where);

            where = FilterBuildUtils.buildVisitorTypeFilter("", paramMap, where);
            where = FilterBuildUtils.buildCountryFilter(new ArrayList<>(), paramMap, where);
            where = FilterBuildUtils.buildProvinceFilter(new ArrayList<>(), paramMap, where);

            getListSql += " where " + where.substring(4)+" group by project_name";

            List<ProjectChannel> projectChannelList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                    new BeanPropertyRowMapper<ProjectChannel>(ProjectChannel.class));

            // 获取上一次的项目渠道情况
            Map<Object, Object> oldProjectChannelMap = queueRedisTemplate.opsForHash().entries(redisConstsConfig.getProjectChannelHashKey());

            for (ProjectChannel projectChannel : projectChannelList) {
                if (oldProjectChannelMap.containsKey(projectChannel.getProjectName())) {
                    String oldChannel = oldProjectChannelMap.get(projectChannel.getProjectName()).toString();

                    List<String> oldChannelList = new ArrayList<>(Arrays.asList(oldChannel.split(",")));
                    List<String> currentChannelList = new ArrayList<>(Arrays.asList(projectChannel.getLibs().split(",")));

                    oldChannelList.addAll(currentChannelList);
                    oldChannelList = oldChannelList.stream().distinct().collect(Collectors.toList());
                    oldProjectChannelMap.put(projectChannel.getProjectName(), String.join(",", oldChannelList));
                } else {
                    oldProjectChannelMap.put(projectChannel.getProjectName(), projectChannel.getLibs());
                }
            }
            // 缓存到redis
            RedisSerializer<String> rs = (RedisSerializer<String>) queueRedisTemplate.getKeySerializer();
            queueRedisTemplate.executePipelined(new RedisCallback<Object>() {
                @Override
                public Object doInRedis(RedisConnection connection) throws DataAccessException {
                    byte[] byKey = rs.serialize(redisConstsConfig.getProjectChannelHashKey());
                    for (Map.Entry<Object, Object> entry : oldProjectChannelMap.entrySet()) {
                        connection.hSet(byKey, rs.serialize(entry.getKey().toString()), rs.serialize(entry.getValue().toString()));
                    }
                    connection.set(rs.serialize(redisConstsConfig.getLatestTimeOfCacheChannelKey()), rs.serialize(String.valueOf(System.currentTimeMillis())));
                    return null;
                }
            });
        } catch (Exception ex) {
            logger.error("load loadChannelList err", ex);
        }
    }

    @Scheduled(fixedRate = 3600000)
    @Override
    public void loadProjectStatDateCount() {
        try {
            List<ProjectStatDateCount> projectStatDateCountList = clickHouseJdbcTemplate.query("select countDistinct(stat_date) as day_count,project_name from flow_trend_bydate where  stat_date>='2024-01-01' group by project_name", new BeanPropertyRowMapper<ProjectStatDateCount>(ProjectStatDateCount.class));
            for (ProjectStatDateCount projectStatDateCount : projectStatDateCountList) {
                constsDataHolder.getHtProjectStatDateCount().put(projectStatDateCount.getProjectName(), projectStatDateCount.getDayCount());
            }
        } catch (Exception ex) {
            logger.error("load ProjectStatDateCount err", ex);
        }
    }
}
