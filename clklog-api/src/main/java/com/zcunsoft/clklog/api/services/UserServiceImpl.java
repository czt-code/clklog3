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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.zcunsoft.clklog.api.cfg.ClklogApiSetting;
import com.zcunsoft.clklog.api.cfg.RedisConstsConfig;
import com.zcunsoft.clklog.api.entity.clickhouse.*;
import com.zcunsoft.clklog.api.models.channel.*;
import com.zcunsoft.clklog.api.models.enums.SortType;
import com.zcunsoft.clklog.api.models.enums.VisitorType;
import com.zcunsoft.clklog.api.models.eventanalysis.enums.DimensionType;
import com.zcunsoft.clklog.api.models.summary.*;
import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import com.zcunsoft.clklog.api.models.trend.GetFlowTotalResponse;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendTotalRequest;
import com.zcunsoft.clklog.api.models.user.*;
import com.zcunsoft.clklog.api.models.uservisit.BaseUserVisit;
import com.zcunsoft.clklog.api.models.uservisit.GetUserLatestTimebydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitRequest;
import com.zcunsoft.clklog.api.models.visitor.*;
import com.zcunsoft.clklog.api.poi.DownloadUserListRequest;
import com.zcunsoft.clklog.api.services.utils.FilterBuildUtils;
import com.zcunsoft.clklog.api.services.utils.TrendUtils;
import com.zcunsoft.clklog.api.utils.MathUtils;
import com.zcunsoft.clklog.api.utils.TimeUtils;
import com.zcunsoft.clklog.common.utils.ObjectMapperUtil;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户统计服务.
 */
@Service
public class UserServiceImpl implements IUserService {


    private final NamedParameterJdbcTemplate clickHouseJdbcTemplate;

    private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    private final ClklogApiSetting clklogApiSetting;

    private final ObjectMapperUtil objectMapper;

    private final StringRedisTemplate queueRedisTemplate;

    private final RedisConstsConfig redisConstsConfig;

    private final EventStorage eventStorage;

    private final String eventJsonStorage = "json";

    /**
     * Instantiates a new Report service.
     *
     * @param clickHouseJdbcTemplate the click house jdbc template
     * @param clklogApiSetting       the clklog api setting
     * @param objectMapper           the object mapper
     * @param redisConstsConfig      the redis consts config
     * @param queueRedisTemplate     the queue redis template
     */
    public UserServiceImpl(NamedParameterJdbcTemplate clickHouseJdbcTemplate, ClklogApiSetting clklogApiSetting, ObjectMapperUtil objectMapper, RedisConstsConfig redisConstsConfig, StringRedisTemplate queueRedisTemplate, EventStorage eventStorage) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.clklogApiSetting = clklogApiSetting;
        this.objectMapper = objectMapper;
        this.redisConstsConfig = redisConstsConfig;
        this.queueRedisTemplate = queueRedisTemplate;
        this.eventStorage = eventStorage;
    }

    private static final ThreadLocal<DecimalFormat> decimalFormat = ThreadLocal.withInitial(() -> new DecimalFormat("0.####"));

    private final ThreadLocal<DateFormat> yMdHmsFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    @Override
    public GetUserSummaryResponse getUser(GetUserSummaryRequest getUserRequest) {
        GetUserSummaryResponse response = new GetUserSummaryResponse();

        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select is_first_day,sum(pv) as pv,sum(ip_count) as ip_count,sum(visit_count) as visit_count,sum(uv) as uv, sum(visit_time) as visit_time,sum(bounce_count) as bounce_count from flow_trend_bydate t";

        BaseSummaryRequest request = getUserRequest;

        String summaryWhere = buildSummaryWhere(request, paramMap, false);

        if (StringUtils.isNotBlank(summaryWhere)) {
            getListSql += " where   " + summaryWhere.substring(4);
        }
        getListSql += " group by is_first_day";

        List<UserSummarybydate> userList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserSummarybydate>(UserSummarybydate.class));

        GetUserSummaryResponseData responseData = new GetUserSummaryResponseData();

        Optional<UserSummarybydate> optionalUserOld = userList.stream()
                .filter(f -> f.getIsFirstDay().equalsIgnoreCase("false")).findAny();
        if (optionalUserOld.isPresent()) {
            FlowSummary flowSummary = assemblyFlowSummary(optionalUserOld.get());
            responseData.setOldVisitor(flowSummary);

        }
        Optional<UserSummarybydate> optionalUserNew = userList.stream()
                .filter(f -> f.getIsFirstDay().equalsIgnoreCase("true")).findAny();
        if (optionalUserNew.isPresent()) {
            FlowSummary flowSummary = assemblyFlowSummary(optionalUserNew.get());
            responseData.setNewVisitor(flowSummary);

        }
        response.setData(responseData);
        return response;
    }

    @Override
    public GetUserDetailResponse getUserDetail(GetUserDetailRequest getUserDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.is_first_day as is_first_day,sum(pv) as pv,sum(uv) as uv,sum(ip_count) as ip_count,sum(visit_time) as visit_time,sum(visit_count) as visit_count,sum(new_uv) as new_uv,sum(bounce_count) as bounce_count from flow_trend_bydate t";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getUserDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getUserDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getUserDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getUserDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getUserDetailRequest.getProvince(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " group by t.is_first_day ";
        List<FlowTrendbydate> userDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));
        GetUserDetailResponse response = new GetUserDetailResponse();
        FlowTrendbydate totalUserDetailbydate = null;
        Optional<FlowTrendbydate> optionalUserDetailbydate = userDetailbydateList.stream()
                .filter(f -> f.getIsFirstDay().equalsIgnoreCase("all")).findAny();
        if (optionalUserDetailbydate.isPresent()) {
            totalUserDetailbydate = optionalUserDetailbydate.get();
        }

        List<FlowDetail> userDetailList = new ArrayList<FlowDetail>();
        for (FlowTrendbydate userDetailbydate : userDetailbydateList) {
            FlowDetail flowDetail = assemblyFlowDetail(userDetailbydate, totalUserDetailbydate);
            flowDetail.setVisitorType(VisitorType.getName(userDetailbydate.getIsFirstDay()));
            userDetailList.add(flowDetail);
        }
        response.setData(userDetailList);
        return response;
    }

    @Override
    public GetUserTotalResponse getUserTotal(GetUserDetailRequest getUserDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListUserDetailSql = "select sum(uv) as uv,sum(new_uv) as newUv from flow_trend_bydate t ";
        String getListUserLifeSql = "select sum(revisit_uv) as revisitUv,sum(silent_uv) as silentUv,sum(churn_uv) as churnUv from user_life_bydate t ";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getUserDetailRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getUserDetailRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getUserDetailRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserDetailRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getUserDetailRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getUserDetailRequest.getProvince(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListUserLifeSql += " where  " + where.substring(4);
        }
        where = FilterBuildUtils.buildVisitorTypeFilter(getUserDetailRequest.getVisitorType(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {

            getListUserDetailSql += " where " + where.substring(4);
        }

        FlowTrendbydate userDetailbydate = clickHouseJdbcTemplate.queryForObject(getListUserDetailSql,
                paramMap, new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));
        UserLifebydate userLifebydate = clickHouseJdbcTemplate.queryForObject(getListUserLifeSql, paramMap,
                new BeanPropertyRowMapper<UserLifebydate>(UserLifebydate.class));
        GetUserTotalResponse response = new GetUserTotalResponse();
        UserTotal userTotal = new UserTotal();
        if (userDetailbydate != null) {
            userTotal.setUv(userDetailbydate.getUv());
            userTotal.setNewUv(userDetailbydate.getNewUv());
            if (userDetailbydate.getUv() > 0) {
                float visitRate = userDetailbydate.getNewUv() * 1.0f / userDetailbydate.getUv();
                userTotal.setVisitRate(Float.parseFloat(decimalFormat.get().format(visitRate)));
            }

        }
        if (userLifebydate != null
                && !VisitorType.New.getName().equalsIgnoreCase(getUserDetailRequest.getVisitorType())) {
            userTotal.setChurn(userLifebydate.getChurnUv());
            userTotal.setRevisit(userLifebydate.getRevisitUv());
            userTotal.setSilent(userLifebydate.getSilentUv());
        }
        response.setData(userTotal);
        return response;
    }

    @Override
    public GetUserChannelResponse getUserChannel(GetUserChannelRequest getUserChannelRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.lib as lib,sum(pv) as pv,sum(uv) as uv,sum(ip_count) as ip_count,sum(visit_time) as visit_time,sum(visit_count) as visit_count,sum(new_uv) as new_uv,sum(bounce_count) as bounce_count from flow_trend_bydate t";
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getUserChannelRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getUserChannelRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getUserChannelRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserChannelRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getUserChannelRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getUserChannelRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeFilter(getUserChannelRequest.getVisitorType(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " group by t.lib ";
        List<FlowTrendbydate> userDetailbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<FlowTrendbydate>(FlowTrendbydate.class));
        GetUserChannelResponse response = new GetUserChannelResponse();
        List<GetUserChannelResponseData> getUserChannelResponseList = new ArrayList<GetUserChannelResponseData>();
        for (FlowTrendbydate userDetailbydate : userDetailbydateList) {
            GetUserChannelResponseData getUserChannelResponseData = new GetUserChannelResponseData();
            getUserChannelResponseData.setChannel(getLibTypeName(userDetailbydate.getLib()));

            FlowDetail flowDetail = assemblyFlowDetail(userDetailbydate, userDetailbydate);
            UserChannel userChannel = new UserChannel();
            userChannel.setAvgPv(flowDetail.getAvgPv());
            userChannel.setAvgVisitTime(flowDetail.getAvgVisitTime());
            userChannel.setBounceRate(flowDetail.getBounceRate());
            userChannel.setIpCount(flowDetail.getIpCount());
            userChannel.setPv(flowDetail.getPv());
            userChannel.setUv(flowDetail.getUv());
            userChannel.setVisitCount(flowDetail.getVisitCount());
            getUserChannelResponseData.setVisitorChannel(userChannel);
            getUserChannelResponseList.add(getUserChannelResponseData);
        }
        response.setData(getUserChannelResponseList);
        return response;
    }

    @Override
    public GetUserListPageResponse getUserList(GetUserListPageRequest getUserListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(visit_count) as visit_count,sum(visit_time) as visit_time,max(latest_time) as latest_time from user_detail_byinfo t";
        String getListSql = "select t.user_id, arrayStringConcat(groupUniqArray(t.is_first_day),',') as is_first_day,arrayStringConcat(groupUniqArray(t.distinct_ids),',') as distinct_ids," + selectSql;
        String getCountSql = "select count(1) from (select t.user_id from user_detail_byinfo t";
        String where = "";

        where = FilterBuildUtils.buildChannelByFuzzyFilter(getUserListPageRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(getUserListPageRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getUserListPageRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserListPageRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryByFuzzyFilter(getUserListPageRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByFuzzyFilter(getUserListPageRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeByFuzzyFilter(getUserListPageRequest.getVisitorType(), paramMap,
                where);
        where = FilterBuildUtils.buildUserIdFilter(getUserListPageRequest.getUserId(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.pv > 0 and t.visit_count > 0 and " + where;
            getCountSql += " where t.pv > 0 and t.visit_count > 0 and " + where;
        }
        getListSql += " group by t.user_id";
        String sortSql = SortType.getSortSql(SortType.VisitorList, getUserListPageRequest.getSortName(),
                getUserListPageRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit " + (getUserListPageRequest.getPageNum() - 1) * getUserListPageRequest.getPageSize()
                + "," + getUserListPageRequest.getPageSize();

        getCountSql += " group by t.user_id)";
        List<UserDetailbyinfo> userDetailbyinfoList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserDetailbyinfo>(UserDetailbyinfo.class));

        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);

        List<UserSlimInfo> userSlimInfoList = new ArrayList<>();

        GetUserListPageResponse response = new GetUserListPageResponse();
        GetUserListPageResponseData responseData = new GetUserListPageResponseData();
        for (UserDetailbyinfo userDetailbyinfo : userDetailbyinfoList) {
            UserSlimInfo userSlimInfo = new UserSlimInfo();
            if (userDetailbyinfo.getVisitCount() > 0) {
                float avgPv = userDetailbyinfo.getPv() * 1.0f / userDetailbyinfo.getVisitCount();
                userSlimInfo.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
            }

            userSlimInfo.setUserId(userDetailbyinfo.getUserId());
            userSlimInfo.setVisitorType(isFirstDayToConvert(userDetailbyinfo.getIsFirstDay()));
            userSlimInfo.setLatestTime(userDetailbyinfo.getLatestTime());
            userSlimInfo.setPv(userDetailbyinfo.getPv());
            userSlimInfo.setVisitCount(userDetailbyinfo.getVisitCount());
            userSlimInfo.setVisitTime(userDetailbyinfo.getVisitTime());
            userSlimInfo.setDistinctIds(userDetailbyinfo.getDistinctIds());
            userSlimInfoList.add(userSlimInfo);
        }
        responseData.setRows(userSlimInfoList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetUserSessionListPageResponse getUserSessionList(
            GetUserSessionListPageRequest getUserSessionListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.user_id,t.event_session_id,t.sourcesite,t.searchword,t.client_ip,t.province,t.pv,t.first_time,t.visit_time,t.pv from user_detail_bysession t";
        String getCountSql = "select count(1) from user_detail_bysession t";
        List<UserDetailbysession> userDetailbysessionList = new ArrayList<UserDetailbysession>();
        Long total = 0L;
        StringBuilder whereBuilder = new StringBuilder();
        if (StringUtils.isNotBlank(getUserSessionListPageRequest.getUserId())) {
            whereBuilder.append(" and t.user_id = (:userId)");
            paramMap.addValue("userId", getUserSessionListPageRequest.getUserId());
        }
        if (StringUtils.isNotBlank(getUserSessionListPageRequest.getProjectName())) {
            whereBuilder.append(" and t.project_name = (:projectName)");
            paramMap.addValue("projectName", getUserSessionListPageRequest.getProjectName());
        }

        whereBuilder.append(" and pv > 0");
        String whereClause = whereBuilder.toString().substring(4);
        getListSql += " where " + whereClause;
        getCountSql += " where " + whereClause;
        getListSql += " order by first_time desc limit "
                + (getUserSessionListPageRequest.getPageNum() - 1)
                * getUserSessionListPageRequest.getPageSize()
                + "," + getUserSessionListPageRequest.getPageSize();
        userDetailbysessionList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserDetailbysession>(UserDetailbysession.class));
        total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);

        List<UserSession> userSessionList = new ArrayList<>();
        GetUserSessionListPageResponse response = new GetUserSessionListPageResponse();
        GetUserSessionListPageResponseData responseData = new GetUserSessionListPageResponseData();
        for (UserDetailbysession userDetailbysession : userDetailbysessionList) {
            UserSession userSession = new UserSession();
            userSession.setUserId(userDetailbysession.getUserId());

            userSession.setFirstTime(userDetailbysession.getFirstTime());
            userSession.setVisitTime(userDetailbysession.getVisitTime());
            userSession.setEventSessionId(userDetailbysession.getEventSessionId());
            userSession.setPv(userDetailbysession.getPv());

            userSession.setSourcesite(userDetailbysession.getSourcesite());
            userSession.setSearchword(userDetailbysession.getSearchword());
            List<UserSessionDetail> rows = new ArrayList<UserSessionDetail>();
            if (StringUtils.isNotBlank(userDetailbysession.getClientIp())) {
                String[] clientIps = userDetailbysession.getClientIp().split(",", -1);
                String[] provinces = userDetailbysession.getProvince().split(",", -1);
                for (int i = 0; i < clientIps.length; i++) {
                    UserSessionDetail detail = new UserSessionDetail();
                    detail.setClientIp(clientIps[i]);
                    detail.setProvince(provinces[i]);
                    rows.add(detail);
                }
            }
            userSession.setRows(rows);
            userSessionList.add(userSession);
        }
        responseData.setRows(userSessionList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    private UserDetailbysession getUserSession(String distinctId, String eventSessionId, String projectName) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.user_id,t.event_session_id as event_session_id,t.stat_date as stat_date from user_detail_bysession t";
        UserDetailbysession userDetailbysession = null;
        if (StringUtils.isNotBlank(distinctId) && StringUtils.isNotBlank(eventSessionId)) {
            getListSql += " where t.user_id = (:userId) and t.event_session_id = (:eventSessionId) ";
            if (StringUtils.isNotBlank(projectName)) {
                getListSql += "and t.project_name = :projectName";
                paramMap.addValue("projectName", projectName);
            }
            getListSql += " order by stat_date asc limit 1";
            paramMap.addValue("userId", distinctId);
            paramMap.addValue("eventSessionId", eventSessionId);
            List<UserDetailbysession> userDetailbysessionList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                    new BeanPropertyRowMapper<UserDetailbysession>(UserDetailbysession.class));
            userDetailbysession = (userDetailbysessionList != null && userDetailbysessionList.size() > 0)
                    ? userDetailbysessionList.get(0)
                    : new UserDetailbysession();
        }
        return userDetailbysession;
    }

    @Override
    public GetUserSessionUriListPageResponse getUserSessionUriList(
            GetUserSessionUriListPageRequest getUserSessionUriListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.user_id,t.raw_url as uri,t.event_session_id as event_session_id,t.log_time as log_time,t.title as title from log_analysis t ";
        List<LogAnalysisbydate> logAnalysisbydateList = new ArrayList<LogAnalysisbydate>();
        Long total = 0L;
        if (StringUtils.isNotBlank(getUserSessionUriListPageRequest.getUserId())
                && StringUtils.isNotBlank(getUserSessionUriListPageRequest.getEventSessionId())) {
            StringBuilder whereBuilder = new StringBuilder(
                    " where t.event in('$pageview','$AppViewScreen','$MPViewScreen','ClkViewScreen') and t.user_id = (:userId)  and t.event_session_id = (:eventSessionId) ");
            paramMap.addValue("userId", getUserSessionUriListPageRequest.getUserId());
            paramMap.addValue("eventSessionId", getUserSessionUriListPageRequest.getEventSessionId());
            if (StringUtils.isNotBlank(getUserSessionUriListPageRequest.getProjectName())) {
                whereBuilder.append(" and t.project_name = (:projectName) ");
                paramMap.addValue("projectName", getUserSessionUriListPageRequest.getProjectName());
            }
            getListSql += whereBuilder.toString();
            String sessionStartDate = "";
            if (getUserSessionUriListPageRequest.getFirstTime() != null) {
                sessionStartDate = this.yMdFORMAT.get().format(getUserSessionUriListPageRequest.getFirstTime());
            } else {
                UserDetailbysession userDetailbysession = getUserSession(
                        getUserSessionUriListPageRequest.getUserId(),
                        getUserSessionUriListPageRequest.getEventSessionId(),
                        getUserSessionUriListPageRequest.getProjectName());
                if (userDetailbysession.getStatDate() != null) {
                    sessionStartDate = this.yMdFORMAT.get().format(userDetailbysession.getStatDate());
                }
            }
            if (StringUtils.isNotBlank(sessionStartDate)) {
                getListSql += " and t.stat_date>=:statDate";
                paramMap.addValue("statDate", sessionStartDate);
            }
            getListSql += " order by t.log_time asc limit "
                    + (getUserSessionUriListPageRequest.getPageNum() - 1)
                    * getUserSessionUriListPageRequest.getPageSize()
                    + "," + getUserSessionUriListPageRequest.getPageSize();
            logAnalysisbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                    new BeanPropertyRowMapper<LogAnalysisbydate>(LogAnalysisbydate.class));
        }
        List<UserSessionUri> userSessionUriListList = new ArrayList<>();
        GetUserSessionUriListPageResponse response = new GetUserSessionUriListPageResponse();
        GetUserSessionUriListPageResponseData responseData = new GetUserSessionUriListPageResponseData();
        for (LogAnalysisbydate logAnalysisbydate : logAnalysisbydateList) {
            UserSessionUri userSessionUri = new UserSessionUri();
            userSessionUri.setUserId(logAnalysisbydate.getUserId());
            userSessionUri.setUri(logAnalysisbydate.getUri());
            userSessionUri.setTitle(logAnalysisbydate.getTitle());
            userSessionUri.setEventSessionId(logAnalysisbydate.getEventSessionId());
            userSessionUri.setLogTime(logAnalysisbydate.getLogTime());
            userSessionUriListList.add(userSessionUri);
        }
        responseData.setRows(userSessionUriListList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetUserDetailInfoResponse getUserDetailInfo(GetUserDetailInfoRequest getUserDetailInfoRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getUserDetailInfoSql = "select * from user_detail_byinfo t ";
        if (StringUtils.isNotBlank(getUserDetailInfoRequest.getUserId())) {
            getUserDetailInfoSql += " where t.user_id = (:userId) ";
            paramMap.addValue("userId", getUserDetailInfoRequest.getUserId());
        }
        getUserDetailInfoSql += " order by t.latest_time desc";

        List<UserDetailbyinfo> userDetailbyinfoList = clickHouseJdbcTemplate.query(getUserDetailInfoSql, paramMap,
                new BeanPropertyRowMapper<UserDetailbyinfo>(UserDetailbyinfo.class));

        GetUserDetailInfoResponse response = new GetUserDetailInfoResponse();
        UserDetailInfo userDetailInfo = new UserDetailInfo();
        Timestamp firstTime = null;
        Timestamp latestTime = null;
        Long pv = 0L;
        Long visitCount = 0L;
        Long visitTime = 0L;
        List<String> areaInfoList = new ArrayList<>();
        List<String> distinctIdList = new ArrayList<>();
        for (int i = 0; i < userDetailbyinfoList.size(); i++) {
            UserDetailbyinfo userDetailbyinfo = userDetailbyinfoList.get(i);

            if (firstTime == null || firstTime.getTime() > userDetailbyinfo.getFirstTime().getTime()) {
                firstTime = userDetailbyinfo.getFirstTime();
            }
            if (latestTime == null || latestTime.getTime() < userDetailbyinfo.getLatestTime().getTime()) {
                latestTime = userDetailbyinfo.getLatestTime();
            }
            pv += userDetailbyinfo.getPv();
            visitCount += userDetailbyinfo.getVisitCount();
            visitTime += userDetailbyinfo.getVisitTime();

            String[] clientIpArr = userDetailbyinfo.getClientIp().split(",", -1);
            String[] countryArr = userDetailbyinfo.getCountry().split(",", -1);
            String[] provinceArr = userDetailbyinfo.getProvince().split(",", -1);
            String[] cityArr = userDetailbyinfo.getCity().split(",", -1);
            String[] manuArr = userDetailbyinfo.getManufacturer().split(",", -1);
            String[] distinctIdArr = userDetailbyinfo.getDistinctIds().split(",");
            for (String distinctId : distinctIdArr) {
                if (!distinctIdList.contains(distinctId)) {
                    distinctIdList.add(distinctId);
                }
            }

            int j = countryArr.length;
            if (i == 0) {
                userDetailInfo.setChannel(getLibTypeName(userDetailbyinfo.getLib()));
                userDetailInfo.setCity(cityArr[cityArr.length - 1]);
                userDetailInfo.setClientIp(clientIpArr[clientIpArr.length - 1]);
                userDetailInfo.setCountry(countryArr[countryArr.length - 1]);
                userDetailInfo.setUserId(userDetailbyinfo.getUserId());
                userDetailInfo.setVisitorType(isFirstDayToConvert(userDetailbyinfo.getIsFirstDay()));
                userDetailInfo.setManufacturer(manuArr[manuArr.length - 1]);
            }

            for (int k = 0; k < j; k++) {
                String areaInfo = countryArr[k] + "," + provinceArr[k] + "," + cityArr[k];
                if (!areaInfoList.contains(areaInfo)) {
                    areaInfoList.add(areaInfo);
                }
            }
        }
        userDetailInfo.setDistinctIds(String.join(",", distinctIdList));

        if (visitCount > 0) {
            float avgPv = pv * 1.0f / visitCount;
            userDetailInfo.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
            float avgVisitTime = visitTime * 1.0f
                    / visitCount;
            userDetailInfo.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));
        }
        userDetailInfo.setFirstTime(firstTime);
        userDetailInfo.setLatestTime(latestTime);
        userDetailInfo.setPv(pv);
        userDetailInfo.setVisitCount(visitCount);
        userDetailInfo.setVisitTime(visitTime);

        List<UserArea> userAreaList = new ArrayList<UserArea>();
        for (String areaInfo : areaInfoList) {
            String[] areaInfoArr = areaInfo.split(",", -1);
            UserArea area = new UserArea();
            area.setCountry(areaInfoArr[0]);
            area.setProvince(areaInfoArr[1]);
            area.setCity(areaInfoArr[2]);

            userAreaList.add(area);
        }
        userDetailInfo.setAreaList(userAreaList);
        response.setData(userDetailInfo);
        return response;
    }

    @Override
    public List<FlowDetail> getAllUserList(DownloadUserListRequest downloadUserListRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String selectSql = "sum(pv) as pv,sum(visit_count) as visit_count,sum(visit_time) as visit_time,max(latest_time) as latest_time from user_detail_byinfo t";
        String getListSql = "select t.user_id,arrayStringConcat(groupUniqArray(t.is_first_day),',') as is_first_day," + selectSql;
        String where = "";

        where = FilterBuildUtils.buildChannelByFuzzyFilter(downloadUserListRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(downloadUserListRequest.getStartTime(), paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(downloadUserListRequest.getEndTime(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(downloadUserListRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryByFuzzyFilter(downloadUserListRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByFuzzyFilter(downloadUserListRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildVisitorTypeByFuzzyFilter(downloadUserListRequest.getVisitorType(), paramMap,
                where);

        where = FilterBuildUtils.buildUserIdFilter(downloadUserListRequest.getUserId(), paramMap, where);

        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where t.pv > 0 and t.visit_count > 0 and " + where;
        }
        getListSql += " group by t.user_id";
        getListSql += " order by pv desc ";
        List<UserDetailbyinfo> userDetailbyinfoList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<UserDetailbyinfo>(UserDetailbyinfo.class));

        List<FlowDetail> flowDetailList = new ArrayList<>();

        for (UserDetailbyinfo userDetailbyinfo : userDetailbyinfoList) {
            FlowDetail flowDetail = new FlowDetail();

            flowDetail.setUserId(userDetailbyinfo.getUserId());
            flowDetail.setLatestTime(userDetailbyinfo.getLatestTime());
            flowDetail.setVisitCount(userDetailbyinfo.getVisitCount());
            flowDetail.setPv(userDetailbyinfo.getPv());
            flowDetail.setVisitTime(userDetailbyinfo.getVisitTime());
            flowDetail.setVisitorType(isFirstDayToConvert(userDetailbyinfo.getIsFirstDay()));
            if (userDetailbyinfo.getVisitCount() > 0) {
                float avgPv = userDetailbyinfo.getPv() * 1.0f / userDetailbyinfo.getVisitCount();
                flowDetail.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
            } else {
                flowDetail.setAvgPv(0.0f);
            }
            flowDetail.setDistinctId(userDetailbyinfo.getDistinctIds());
            flowDetailList.add(flowDetail);
        }
        return flowDetailList;
    }

    @Override
    public GetUserPropResponse getUserProp(GetUserPropRequest getUserPropRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String sql = "";
        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            sql ="select toString(t.user_prop) as user_prop from log_user";
        } else {
            sql = "select t.user_prop from `log_user_" + getUserPropRequest.getProjectName() + "`";
        }
        sql += " t where t.project_name = :project_name and t.user_id = :user_id order by flush_time desc limit 1";

        paramMap.addValue("project_name", getUserPropRequest.getProjectName());
        paramMap.addValue("user_id", getUserPropRequest.getUserId());
        HashMap<String, Object> propMap = new HashMap<>();
        List<String> userPropList = clickHouseJdbcTemplate.queryForList(sql, paramMap, String.class);

        Map<Object, Object> userPropConfMap = queueRedisTemplate.opsForHash().entries(redisConstsConfig.getUserPropMapKey() + "_" + getUserPropRequest.getProjectName());

        for (String userProp : userPropList) {
            if (StringUtils.isNotBlank(userProp)) {
                try {
                    JsonNode jn = objectMapper.readTree(userProp);

                    jn.fieldNames().forEachRemaining(propName -> {
                        String propDisplayName = propName;
                        if (userPropConfMap.containsKey(propDisplayName)) {
                            String[] propInfoArr = userPropConfMap.get(propDisplayName).toString().split(",");
                            propDisplayName = propInfoArr[propInfoArr.length - 1];
                        }
                        propMap.put(propDisplayName, jn.get(propName));
                    });
                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                }
            }
        }


        GetUserPropResponse response = new GetUserPropResponse();

        response.setData(propMap);
        return response;
    }

    private String isFirstDayToConvert(String isFirstDays) {
        List<String> userTypeList = new ArrayList<>();
        String[] isFirstDayArr = isFirstDays.split(",");

        for (String isFirstDay : isFirstDayArr) {
            if ("true".equalsIgnoreCase(isFirstDay)) {
                userTypeList.add("新访客");
            } else if ("false".equalsIgnoreCase(isFirstDay)) {
                userTypeList.add("老访客");
            } else if ("all".equalsIgnoreCase(isFirstDay)) {
                userTypeList.add("全部");
            }
        }
        return userTypeList.stream().distinct().collect(Collectors.joining(","));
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
            if (totalBaseDetailbydate.getNewUv() > 0) {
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

    private FlowSummary assemblyFlowSummary(UserSummarybydate userSummarybydate) {
        FlowSummary flowSummary = new FlowSummary();
        flowSummary.setPv(userSummarybydate.getPv());
        flowSummary.setIpCount(userSummarybydate.getIpCount());
        flowSummary.setVisitCount(userSummarybydate.getVisitCount());
        flowSummary.setUv(userSummarybydate.getUv());
        flowSummary.setAvgPv(0F);
        flowSummary.setAvgVisitTime(0F);
        flowSummary.setBounceRate(0F);
        flowSummary.setChannel(userSummarybydate.getLib());
        if (userSummarybydate.getVisitCount() > 0) {
            float avgPv = userSummarybydate.getPv() * 1.0f / userSummarybydate.getVisitCount();
            flowSummary.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

            float avgVisitTime = userSummarybydate.getVisitTime() * 1.0f / userSummarybydate.getVisitCount();
            flowSummary.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

            float bounceRate = userSummarybydate.getBounceCount() * 1.0f / userSummarybydate.getVisitCount();
            flowSummary.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
        }
        return flowSummary;
    }

    @Override
    public GetUserBaseTrendResponse getUserActiveTrend(GetUserBaseTrendRequest getUserBaseTrendRequest) {
        return getUserTrend(getUserBaseTrendRequest);
    }

    private GetUserBaseTrendResponse getUserTrend(GetUserBaseTrendRequest getUserBaseTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String where = " and t.time_type=:time_type";
        paramMap.addValue("time_type", getUserBaseTrendRequest.getTimeType());
        where = FilterBuildUtils.buildProjectNameFilter(getUserBaseTrendRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildChannelFilter(getUserBaseTrendRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getUserBaseTrendRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getUserBaseTrendRequest.getProvince(), paramMap, where);

        String sql = "select time_scope,time_type,type,count1,count2 from user_trend t";
        List<GetUserBaseTrend> userDetailList = new ArrayList<>();
        if (DimensionType.day.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            long startTime = 1688140800000L;
            if (getUserBaseTrendRequest.getStartTime() != null) {
                /* 获取前一天的数据 */
                startTime = getUserBaseTrendRequest.getStartTime().getTime() - DateUtils.MILLIS_PER_DAY;
            }
            where += " and t.time_scope>=:starttime";
            paramMap.addValue("starttime", yMdFORMAT.get().format(startTime));

            long endTime = TimeUtils.getTodayTimestamp();
            if (getUserBaseTrendRequest.getEndTime() != null) {
                endTime = getUserBaseTrendRequest.getEndTime().getTime();
            }
            where += " and t.time_scope<=:endtime";
            paramMap.addValue("endtime", yMdFORMAT.get().format(getUserBaseTrendRequest.getEndTime()));

            sql += " where " + where.substring(4);
            List<UserTrend> userTrendList = clickHouseJdbcTemplate.query(sql, paramMap, new BeanPropertyRowMapper<UserTrend>(UserTrend.class));

            List<UserBaseSummarybydate> userBaseSummaryDateList = getUserBaseSummary(getUserBaseTrendRequest);

            userDetailList = getUserBaseTrendByDate(getUserBaseTrendRequest, startTime, endTime, userTrendList, userBaseSummaryDateList);

        } else if (DimensionType.week.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            long[] startFrame = new long[]{1688313600000L, 1688832000000L};
            if (getUserBaseTrendRequest.getStartTime() != null) {
                long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(getUserBaseTrendRequest.getStartTime());
                /* 获取前一周的数据 */
                startFrame[0] = weekframe[0] - DateUtils.MILLIS_PER_DAY * 7L;
                startFrame[1] = weekframe[1] - DateUtils.MILLIS_PER_DAY * 7L;
            }
            String leftFrame = yMdFORMAT.get().format(new Timestamp(startFrame[0]));
            String rightFrame = yMdFORMAT.get().format(new Timestamp(startFrame[1]));
            where += " and t.time_scope>=:starttime";
            paramMap.addValue("starttime", leftFrame + " " + rightFrame);

            Timestamp endTime = getUserBaseTrendRequest.getEndTime();
            if (endTime == null) {
                endTime = TimeUtils.getToday();
            }
            long[] endFrame = TimeUtils.getCurrentWeekTimeFrame(endTime);
            if (endFrame[1] > getUserBaseTrendRequest.getEndTime().getTime()) {
                endFrame[1] = getUserBaseTrendRequest.getEndTime().getTime();
            }
            leftFrame = yMdFORMAT.get().format(new Timestamp(endFrame[0]));
            rightFrame = yMdFORMAT.get().format(new Timestamp(endFrame[1]));
            where += " and t.time_scope<=:endtime";
            paramMap.addValue("endtime", leftFrame + " " + rightFrame);

            sql += " where " + where.substring(4);
            List<UserTrend> userTrendList = clickHouseJdbcTemplate.query(
                    sql, paramMap,
                    new BeanPropertyRowMapper<UserTrend>(UserTrend.class));

            userDetailList = getUserBaseTrendByWeek(getUserBaseTrendRequest, startFrame, endFrame, userTrendList);

        } else if (DimensionType.month.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            long[] startFrame = new long[]{1688140800000L, 1690732800000L};
            if (getUserBaseTrendRequest.getStartTime() != null) {
                long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(getUserBaseTrendRequest.getStartTime());
                /* 获取前一月的数据 */
                startFrame = TimeUtils.getCurrentMonthTimeFrame(new Timestamp(monthframe[0] - DateUtils.MILLIS_PER_DAY));
            }
            String leftFrame = yMdFORMAT.get().format(new Timestamp(startFrame[0]));
            String rightFrame = yMdFORMAT.get().format(new Timestamp(startFrame[1]));
            where += " and t.time_scope>=:starttime";
            paramMap.addValue("starttime", leftFrame + " " + rightFrame);

            Timestamp endTime = getUserBaseTrendRequest.getEndTime();
            if (endTime == null) {
                endTime = TimeUtils.getToday();
            }
            long[] endFrame = TimeUtils.getCurrentMonthTimeFrame(endTime);
            if (endFrame[1] > getUserBaseTrendRequest.getEndTime().getTime()) {
                endFrame[1] = getUserBaseTrendRequest.getEndTime().getTime();
            }
            leftFrame = yMdFORMAT.get().format(new Timestamp(endFrame[0]));
            rightFrame = yMdFORMAT.get().format(new Timestamp(endFrame[1]));
            where += " and t.time_scope<=:endtime";
            paramMap.addValue("endtime", leftFrame + " " + rightFrame);

            sql += " where " + where.substring(4);
            List<UserTrend> userTrendList = clickHouseJdbcTemplate.query(
                    sql, paramMap,
                    new BeanPropertyRowMapper<UserTrend>(UserTrend.class));

            userDetailList = getUserBaseTrendByMonth(getUserBaseTrendRequest, startFrame, endFrame, userTrendList);
        }
        GetUserBaseTrendResponse responseData = new GetUserBaseTrendResponse();
        responseData.setData(userDetailList);
        return responseData;
    }

    private List<UserBaseSummarybydate> getUserBaseSummaryBySpecificDays(
            GetUserBaseTrendRequest getUserBaseTrendRequest, List<String> days) {
        List<UserBaseSummarybydate> userBaseSummaryDateList = new ArrayList<>();
        if (!days.isEmpty()) {
            MapSqlParameterSource paramMap = new MapSqlParameterSource();
            String getUserBaseSummarySql = "select stat_date as stat_date,uv as uv from user_base_summary_bydate t ";

            String where = "";
            where = FilterBuildUtils.buildChannelFilter(getUserBaseTrendRequest.getChannel(), paramMap, where);
            where = FilterBuildUtils.buildProjectNameFilter(getUserBaseTrendRequest.getProjectName(),
                    clklogApiSetting.getProjectName(), paramMap, where);
            where = FilterBuildUtils.buildCountryFilter(getUserBaseTrendRequest.getCountry(), paramMap, where);
            where = FilterBuildUtils.buildProvinceFilter(getUserBaseTrendRequest.getProvince(), paramMap, where);
            where += " and stat_date in (:stat_date)";
            paramMap.addValue("stat_date", days);

            getUserBaseSummarySql += " where " + where.substring(4);
            userBaseSummaryDateList = clickHouseJdbcTemplate.query(
                    getUserBaseSummarySql, paramMap,
                    new BeanPropertyRowMapper<UserBaseSummarybydate>(UserBaseSummarybydate.class));
        }
        return userBaseSummaryDateList;
    }

    private List<UserBaseSummarybydate> getUserBaseSummary(
            GetUserBaseTrendRequest getUserBaseTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getUserBaseSummarySql = "select stat_date as stat_date,sum(uv) as uv from user_base_summary_bydate t ";

        Timestamp startTimeYestday = TimeUtils.getCurrentYesterday(FilterBuildUtils
                .transformFilterTime(getUserBaseTrendRequest.getStartTime(), true, DimensionType.day.getValue()));
        String where = "";
        where = FilterBuildUtils.buildChannelFilter(getUserBaseTrendRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserBaseTrendRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryFilter(getUserBaseTrendRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceFilter(getUserBaseTrendRequest.getProvince(), paramMap, where);
        where = FilterBuildUtils.buildStatDateStartFilter(startTimeYestday, paramMap, where);
        where = FilterBuildUtils.buildStatDateEndFilter(getUserBaseTrendRequest.getEndTime(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getUserBaseSummarySql += " where " + where.substring(4);
        }
        getUserBaseSummarySql += " group by stat_date order by stat_date ";
        List<UserBaseSummarybydate> userBaseSummaryDateList = clickHouseJdbcTemplate.query(
                getUserBaseSummarySql, paramMap,
                new BeanPropertyRowMapper<UserBaseSummarybydate>(UserBaseSummarybydate.class));
        return userBaseSummaryDateList;
    }

    private List<GetUserBaseTrend> getUserBaseTrendByMonth(GetUserBaseTrendRequest getUserBaseTrendRequest, long[] startFrame, long[] endFrame, List<UserTrend> userTrendList) {
        List<String> monthFrameEndList = new ArrayList<>();
        List<GetUserBaseTrend> userDetailList = new ArrayList<>();
        long tmpTime = startFrame[0];
        if (getUserBaseTrendRequest != null) {
            long[] monthFrame = TimeUtils.getCurrentMonthTimeFrame(getUserBaseTrendRequest.getStartTime());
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
            GetUserBaseTrend userTrendDetail = new GetUserBaseTrend();
            userTrendDetail.setStatTime(timeScope);
            String activeTimeScope = timeScope;
            Optional<UserTrend> optionalUserActivebydate = userTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeType().equalsIgnoreCase(DimensionType.month.getValue()) && f.getTimeScope().equalsIgnoreCase(activeTimeScope)).findAny();
            if (optionalUserActivebydate.isPresent()) {
                UserTrend userLifeSummarybydate = optionalUserActivebydate.get();

                userTrendDetail.setActiveCount(userLifeSummarybydate.getCount1());
                userTrendDetail.setNewCount(userLifeSummarybydate.getCount2());
                userTrendDetail.setHistoryCount(
                        userLifeSummarybydate.getCount1() - userLifeSummarybydate.getCount2());
            }

            String revisitTimeScope = timeScope;
            Optional<UserTrend> optionalUserRevisitbydate = userTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("revisit") && f.getTimeScope().equals(revisitTimeScope)).findAny();
            if (optionalUserRevisitbydate.isPresent()) {
                UserTrend userRevisitbydate = optionalUserRevisitbydate.get();
                userTrendDetail.setRevisitCount(userRevisitbydate.getCount1());

                long[] previousMonth = TimeUtils.getCurrentMonthTimeFrame(new Timestamp(tmpTime - DateUtils.MILLIS_PER_DAY));
                String previousMonthScope = yMdFORMAT.get().format(new Timestamp(previousMonth[0])) +
                        " " + yMdFORMAT.get().format(new Timestamp(previousMonth[1]));

                Long lYesterdayDistinctCount = 0L;
                Optional<UserTrend> optionalUserActiveYesterday = userTrendList.stream()
                        .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeType().equalsIgnoreCase(DimensionType.month.getValue()) && f.getTimeScope().equalsIgnoreCase(previousMonthScope)).findAny();
                if (optionalUserActiveYesterday.isPresent()) {
                    lYesterdayDistinctCount = optionalUserActiveYesterday.get().getCount1();
                }
                Long continuousActiveCount = userRevisitbydate.getCount2() == null ? 0
                        : userRevisitbydate.getCount2();
                userTrendDetail.setSilentCount(
                        lYesterdayDistinctCount == null ? 0 : lYesterdayDistinctCount - continuousActiveCount);
            }

            userDetailList.add(userTrendDetail);
            tmpTime = TimeUtils.getCurrentNextMonthFirstDay(new Timestamp(tmpTime));
        } while (tmpTime <= endFrame[0]);

        List<UserBaseSummarybydate> userBaseSummaryDateList = getUserBaseSummaryBySpecificDays(getUserBaseTrendRequest, monthFrameEndList);

        for (GetUserBaseTrend userTrendDetail : userDetailList) {
            Timestamp tmpEndTimeTs = Timestamp.valueOf(userTrendDetail.getStatTime().split(" ", -1)[1] + " 00:00:00");
            Optional<UserBaseSummarybydate> optionalUserBaseSummarybydate = userBaseSummaryDateList.stream()
                    .filter(f -> f.getStatDate().equals(tmpEndTimeTs)).findAny();
            if (optionalUserBaseSummarybydate.isPresent()) {
                UserBaseSummarybydate userBaseSummarybydate = optionalUserBaseSummarybydate.get();
                userTrendDetail.setUvCount(userBaseSummarybydate.getUv());
            }
            userTrendDetail.setStatTime(userTrendDetail.getStatTime().replace(" ", " ~ "));
        }

        return userDetailList;
    }

    private List<GetUserBaseTrend> getUserBaseTrendByWeek(GetUserBaseTrendRequest getUserBaseTrendRequest, long[] startFrame, long[] endFrame, List<UserTrend> userTrendList) {
        List<String> weekFrameEndList = new ArrayList<>();
        List<GetUserBaseTrend> userDetailList = new ArrayList<>();
        long tmpTime = startFrame[0];
        if (getUserBaseTrendRequest != null) {
            long[] weekFrame = TimeUtils.getCurrentWeekTimeFrame(getUserBaseTrendRequest.getStartTime());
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
            GetUserBaseTrend userTrendDetail = new GetUserBaseTrend();
            userTrendDetail.setStatTime(timeScope);
            String activeTimeScope = timeScope;
            Optional<UserTrend> optionalUserActivebydate = userTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeType().equalsIgnoreCase(DimensionType.week.getValue()) && f.getTimeScope().equalsIgnoreCase(activeTimeScope)).findAny();
            if (optionalUserActivebydate.isPresent()) {
                UserTrend userLifeSummarybydate = optionalUserActivebydate.get();

                userTrendDetail.setActiveCount(userLifeSummarybydate.getCount1());
                userTrendDetail.setNewCount(userLifeSummarybydate.getCount2());
                userTrendDetail.setHistoryCount(
                        userLifeSummarybydate.getCount1() - userLifeSummarybydate.getCount2());
            }

            String revisitTimeScope = timeScope;
            Optional<UserTrend> optionalUserRevisitbydate = userTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("revisit") && f.getTimeScope().equals(revisitTimeScope)).findAny();
            if (optionalUserRevisitbydate.isPresent()) {
                UserTrend userRevisitbydate = optionalUserRevisitbydate.get();
                userTrendDetail.setRevisitCount(userRevisitbydate.getCount1());

                long[] previousWeek = new long[]{tmpTime - DateUtils.MILLIS_PER_DAY * 7, tmpTime - DateUtils.MILLIS_PER_DAY};
                String previousWeekScope = yMdFORMAT.get().format(new Timestamp(previousWeek[0])) +
                        " " + yMdFORMAT.get().format(new Timestamp(previousWeek[1]));

                Long lYesterdayDistinctCount = 0L;
                Optional<UserTrend> optionalUserActiveYesterday = userTrendList.stream()
                        .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeType().equalsIgnoreCase(DimensionType.week.getValue()) && f.getTimeScope().equalsIgnoreCase(previousWeekScope)).findAny();
                if (optionalUserActiveYesterday.isPresent()) {
                    lYesterdayDistinctCount = optionalUserActiveYesterday.get().getCount1();
                }
                Long continuousActiveCount = userRevisitbydate.getCount2() == null ? 0
                        : userRevisitbydate.getCount2();
                userTrendDetail.setSilentCount(
                        lYesterdayDistinctCount == null ? 0 : lYesterdayDistinctCount - continuousActiveCount);
            }

            userDetailList.add(userTrendDetail);
            tmpTime = tmpTime + DateUtils.MILLIS_PER_DAY * 7;
        } while (tmpTime <= endFrame[0]);

        List<UserBaseSummarybydate> userBaseSummaryDateList = getUserBaseSummaryBySpecificDays(getUserBaseTrendRequest, weekFrameEndList);

        for (GetUserBaseTrend userTrendDetail : userDetailList) {
            Timestamp tmpEndTimeTs = Timestamp.valueOf(userTrendDetail.getStatTime().split(" ", -1)[1] + " 00:00:00");
            Optional<UserBaseSummarybydate> optionalUserBaseSummarybydate = userBaseSummaryDateList.stream()
                    .filter(f -> f.getStatDate().equals(tmpEndTimeTs)).findAny();
            if (optionalUserBaseSummarybydate.isPresent()) {
                UserBaseSummarybydate userBaseSummarybydate = optionalUserBaseSummarybydate.get();
                userTrendDetail.setUvCount(userBaseSummarybydate.getUv());
            }
            userTrendDetail.setStatTime(userTrendDetail.getStatTime().replace(" ", " ~ "));
        }
        return userDetailList;
    }

    private List<GetUserBaseTrend> getUserBaseTrendByDate(GetUserBaseTrendRequest getUserBaseTrendRequest, long startTime, long endTime, List<UserTrend> userTrendList, List<UserBaseSummarybydate> userBaseSummaryDateList) {
        List<GetUserBaseTrend> userDetailList = new ArrayList<>();
        long tmpTime = startTime;
        if (getUserBaseTrendRequest != null) {
            tmpTime = getUserBaseTrendRequest.getStartTime().getTime();
        }
        do {
            GetUserBaseTrend userTrendDetail = new GetUserBaseTrend();
            userTrendDetail.setStatTime(yMdFORMAT.get().format(tmpTime));
            String statDate = yMdFORMAT.get().format(tmpTime);
            Timestamp statTs = new Timestamp(tmpTime);

            Optional<UserTrend> optionalUserActivebydate = userTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeScope().equalsIgnoreCase(statDate)).findAny();
            if (optionalUserActivebydate.isPresent()) {
                UserTrend userLifeSummarybydate = optionalUserActivebydate.get();

                userTrendDetail.setActiveCount(userLifeSummarybydate.getCount1());
                userTrendDetail.setNewCount(userLifeSummarybydate.getCount2());
                userTrendDetail.setHistoryCount(
                        userLifeSummarybydate.getCount1() - userLifeSummarybydate.getCount2());
            }

            Optional<UserBaseSummarybydate> optionalUserBaseSummarybydate = userBaseSummaryDateList.stream()
                    .filter(f -> f.getStatDate().equals(statTs)).findAny();
            if (optionalUserBaseSummarybydate.isPresent()) {
                UserBaseSummarybydate userBaseSummarybydate = optionalUserBaseSummarybydate.get();
                userTrendDetail.setUvCount(userBaseSummarybydate.getUv());
            }

            Optional<UserTrend> optionalUserRevisitbydate = userTrendList.stream()
                    .filter(f -> f.getType().equalsIgnoreCase("revisit") && f.getTimeScope().equals(statDate)).findAny();
            if (optionalUserRevisitbydate.isPresent()) {
                UserTrend userRevisitbydate = optionalUserRevisitbydate.get();
                userTrendDetail.setRevisitCount(userRevisitbydate.getCount1());

                String lYesterday = yMdFORMAT.get().format(TimeUtils.getCurrentYesterday(statTs));
                Long lYesterdayDistinctCount = 0L;
                Optional<UserTrend> optionalUserActiveYesterday = userTrendList.stream()
                        .filter(f -> f.getType().equalsIgnoreCase("active") && f.getTimeScope().equalsIgnoreCase(lYesterday)).findAny();
                if (optionalUserActiveYesterday.isPresent()) {
                    lYesterdayDistinctCount = optionalUserActiveYesterday.get().getCount1();
                }
                Long continuousActiveCount = userRevisitbydate.getCount2() == null ? 0
                        : userRevisitbydate.getCount2();
                userTrendDetail.setSilentCount(
                        lYesterdayDistinctCount == null ? 0 : lYesterdayDistinctCount - continuousActiveCount);
            }

            userDetailList.add(userTrendDetail);
            tmpTime = tmpTime + DateUtils.MILLIS_PER_DAY;
        } while (tmpTime <= endTime);

        return userDetailList;
    }

    @Override
    public GetUserBaseTrendResponse getUserRevisitAndSilentTrend(
            GetUserBaseTrendRequest getUserBaseTrendRequest) {
        return getUserTrend(getUserBaseTrendRequest);
    }

    @Override
    public GetUserBaseRemainTrendResponse getUserRemainTrend(
            GetUserBaseTrendRequest getUserBaseTrendRequest) {
        if (DimensionType.day.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            return getUserRemainTrendByData(getUserBaseTrendRequest);
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            return getUserRemainTrendByData(getUserBaseTrendRequest);
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            return getUserRemainTrendByData(getUserBaseTrendRequest);
        }
        return null;
    }

    private GetUserBaseRemainTrendResponse getUserRemainTrendByData(
            GetUserBaseTrendRequest getUserBaseTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        List<String> statDates = new ArrayList<String>();
        Timestamp startTime = FilterBuildUtils.transformFilterTime(getUserBaseTrendRequest.getStartTime(), true,
                getUserBaseTrendRequest.getTimeType());
        Timestamp endTime = FilterBuildUtils.transformFilterTime(getUserBaseTrendRequest.getEndTime(), false,
                getUserBaseTrendRequest.getTimeType());
        if (DimensionType.day.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            startTime = TimeUtils.getCurrentYesterday(startTime);
            Timestamp tmpTime = startTime;
            do {
                statDates.add(this.yMdFORMAT.get().format(tmpTime));
                tmpTime = new Timestamp(tmpTime.getTime() + DateUtils.MILLIS_PER_DAY);
            } while (tmpTime.getTime() <= endTime.getTime());
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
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
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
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
        where = FilterBuildUtils.buildChannelByAllFilter(getUserBaseTrendRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserBaseTrendRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryByAllFilter(getUserBaseTrendRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByAllFilter(getUserBaseTrendRequest.getProvince(), paramMap, where);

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
        selectSql += " from (select countDistinct(user_id) r" + (statDates.size() - 1)
                + " from user_base_bydate t where is_first_day='false' and stat_date= '"
                + this.yMdFORMAT.get().format(endTime) + "'" + where + ")) as latest_col";
        selectSql += " from (SELECT user_id,";
        int m = 0;
        for (int i = 0; i < statDates.size() - 1; i++) {
            selectSql += "retention(";
            for (int j = m; j < statDates.size(); j++) {
                if (DimensionType.day.getValue().equals(getUserBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "stat_date='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "stat_date='" + statDates.get(j) + "',";
                    }
                } else if (DimensionType.week.getValue().equals(getUserBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "toStartOfWeek(stat_date,1)='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "toStartOfWeek(stat_date,1)='" + statDates.get(j) + "',";
                    }
                } else if (DimensionType.month.getValue().equals(getUserBaseTrendRequest.getTimeType())) {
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
        selectSql += " FROM user_base_bydate t where stat_date>='" + this.yMdFORMAT.get().format(startTime) + "' "
                + where + " GROUP BY user_id)";

        List<VisitorChunrAndRemainModel> userChunrAndRemainModelList = clickHouseJdbcTemplate.query(selectSql,
                paramMap, new BeanPropertyRowMapper<VisitorChunrAndRemainModel>(VisitorChunrAndRemainModel.class));
        VisitorChunrAndRemainModel userChunrAndRemainModel = null;
        if (userChunrAndRemainModelList.size() > 0) {
            userChunrAndRemainModel = userChunrAndRemainModelList.get(0);
        }
        GetUserBaseRemainTrendResponse responseData = new GetUserBaseRemainTrendResponse();
        responseData.setData(TrendUtils.getVisitorBaseRemainList(userChunrAndRemainModel,
                getUserBaseTrendRequest.getTimeType()));
        return responseData;
    }

    @Override
    public GetUserBaseChurnTrendResponse getUserChurnTrend(
            GetUserBaseTrendRequest getUserBaseTrendRequest) {
        if (DimensionType.day.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            return getUserChurnTrendByData(getUserBaseTrendRequest);
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            return getUserChurnTrendByData(getUserBaseTrendRequest);
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            return getUserChurnTrendByData(getUserBaseTrendRequest);
        }
        return null;
    }

    /**
     * Gets user churn trend by data.
     *
     * @param getUserBaseTrendRequest the get user base trend request
     * @return the user churn trend by data
     */
    public GetUserBaseChurnTrendResponse getUserChurnTrendByData(
            GetUserBaseTrendRequest getUserBaseTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        List<String> statDates = new ArrayList<String>();
        Timestamp startTime = FilterBuildUtils.transformFilterTime(getUserBaseTrendRequest.getStartTime(), true,
                getUserBaseTrendRequest.getTimeType());
        Timestamp endTime = FilterBuildUtils.transformFilterTime(getUserBaseTrendRequest.getEndTime(), false,
                getUserBaseTrendRequest.getTimeType());
        if (DimensionType.day.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
            startTime = TimeUtils.getCurrentYesterday(startTime);
            Timestamp tmpTime = startTime;
            do {
                statDates.add(this.yMdFORMAT.get().format(tmpTime));
                tmpTime = new Timestamp(tmpTime.getTime() + DateUtils.MILLIS_PER_DAY);
            } while (tmpTime.getTime() <= endTime.getTime());
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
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
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getUserBaseTrendRequest.getTimeType())) {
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
        where = FilterBuildUtils.buildChannelByAllFilter(getUserBaseTrendRequest.getChannel(), paramMap, where);
        where = FilterBuildUtils.buildProjectNameFilter(getUserBaseTrendRequest.getProjectName(),
                clklogApiSetting.getProjectName(), paramMap, where);
        where = FilterBuildUtils.buildCountryByAllFilter(getUserBaseTrendRequest.getCountry(), paramMap, where);
        where = FilterBuildUtils.buildProvinceByAllFilter(getUserBaseTrendRequest.getProvince(), paramMap, where);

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
        selectSql += " from (select countDistinct(user_id) r" + (statDates.size() - 1)
                + " from user_base_bydate t where is_first_day='false' and stat_date= '"
                + this.yMdFORMAT.get().format(endTime) + "'" + where + ")) as latest_col";
        selectSql += " from (SELECT user_id,";
        int m = 0;
        for (int i = 0; i < statDates.size() - 1; i++) {
            selectSql += "retention(";
            for (int j = m; j < statDates.size(); j++) {
                if (DimensionType.day.getValue().equals(getUserBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "stat_date='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "stat_date='" + statDates.get(j) + "',";
                    }
                } else if (DimensionType.week.getValue().equals(getUserBaseTrendRequest.getTimeType())) {
                    if (j == statDates.size() - 1) {
                        selectSql += "toStartOfWeek(stat_date,1)='" + statDates.get(j) + "'";
                    } else {
                        selectSql += "toStartOfWeek(stat_date,1)='" + statDates.get(j) + "',";
                    }
                } else if (DimensionType.month.getValue().equals(getUserBaseTrendRequest.getTimeType())) {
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
        selectSql += " FROM user_base_bydate t where stat_date>='" + this.yMdFORMAT.get().format(startTime) + "' "
                + where + " GROUP BY user_id)";
        selectSql = selectSql.replaceAll("\\+=", "=");
        List<VisitorChunrAndRemainModel> userChunrAndRemainModelList = clickHouseJdbcTemplate.query(selectSql,
                paramMap, new BeanPropertyRowMapper<VisitorChunrAndRemainModel>(VisitorChunrAndRemainModel.class));
        VisitorChunrAndRemainModel userChunrAndRemainModel = null;
        if (userChunrAndRemainModelList.size() > 0) {
            userChunrAndRemainModel = userChunrAndRemainModelList.get(0);
        }
        GetUserBaseChurnTrendResponse responseData = new GetUserBaseChurnTrendResponse();
        responseData.setData(TrendUtils.getVisitorBaseChurnList(userChunrAndRemainModel,
                getUserBaseTrendRequest.getTimeType()));
        return responseData;
    }


    @Override
    public GetUserLatestTimebydateResponse getUserLatestTime(GetUserVisitRequest getUserVisitRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select countDistinct(if(p1.days_diff = 0, p1.user_id, NULL)) AS lt0_uv,countDistinct(if(p1.days_diff = 1, p1.user_id, NULL)) AS lt1_uv,countDistinct(if(p1.days_diff = 2, p1.user_id, NULL)) AS lt2_uv,"
                + "countDistinct(if(p1.days_diff > 2 AND p1.days_diff <=7, p1.user_id, NULL)) AS lt3_7_uv,countDistinct(if(p1.days_diff > 7 AND p1.days_diff <=15, p1.user_id, NULL)) AS lt8_15_uv,"
                + "countDistinct(if(p1.days_diff > 15 AND p1.days_diff <=30, p1.user_id, NULL)) AS lt16_30_uv,countDistinct(if(p1.days_diff > 30 AND p1.days_diff <=90, p1.user_id, NULL)) AS lt31_90_uv,"
                + "countDistinct(if(p1.days_diff > 90 AND p1.days_diff <=180, p1.user_id, NULL)) AS lt91_180_uv,countDistinct(if(p1.days_diff > 180 AND p1.days_diff <=365, p1.user_id, NULL)) AS lt181_365_uv,"
                + "countDistinct(if(p1.days_diff > 365, p1.user_id, NULL)) AS lt365_uv from "
                + "(select user_id as user_id,dateDiff('day',toDate(max(stat_date)),now()) as days_diff from user_base_bydate t ";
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
        getListSql += " group by user_id) p1 ";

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
    public GetLogAnalysisSessionListPageResponse getLogAnalysisListGroupByEventSessionId(
            GetLogAnalysisSessionListPageRequest getLogAnalysisSessionListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t.user_id as distinct_id,count(1) as uri_count,t.event_session_id as event_session_id,max(log_time) as log_time,groupUniqArray(CONCAT(client_ip,',',province)) as clientIp,groupUniqArray(manufacturer) as manufacturer,groupUniqArray(latest_referrer) as latest_referrer from log_analysis t ";
        String getCountSql = "select countDistinct(t.user_id,t.event_session_id) from log_analysis t ";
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
            getListSql += " where t.event in('$pageview','$AppViewScreen','$MPViewScreen','ClkViewScreen') and t.event_session_id <> '' "
                    + where;
            getCountSql += " where t.event in('$pageview','$AppViewScreen','$MPViewScreen','ClkViewScreen') and t.event_session_id <> '' "
                    + where;
        }
        getListSql += " group by user_id,event_session_id order by log_time desc limit "
                + (getLogAnalysisSessionListPageRequest.getPageNum() - 1)
                * getLogAnalysisSessionListPageRequest.getPageSize()
                + "," + getLogAnalysisSessionListPageRequest.getPageSize();

        List<LogAnalysisbydate> logAnalysisbydateList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<LogAnalysisbydate>(LogAnalysisbydate.class));
        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);

        List<LogAnalysisSession> logAnalysisList = new ArrayList<>();
        GetLogAnalysisSessionListPageResponse response = new GetLogAnalysisSessionListPageResponse();
        GetLogAnalysisSessionListPageResponseData responseData = new GetLogAnalysisSessionListPageResponseData();
        List<String> invalidLatestReferrer = new ArrayList<>(Arrays.asList("取值异常", "", "url的domain解析失败"));
        List<String> invalidManufacturer = new ArrayList<>(Arrays.asList("取值异常", ""));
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
                    if (total.getVisitCount() > 0) {
                        float avgPv = total.getPv() * 1.0f / total.getVisitCount();
                        total.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));

                        float avgVisitTime = total.getVisitTime() * 1.0f / total.getVisitCount();
                        total.setAvgVisitTime(Float.parseFloat(decimalFormat.get().format(avgVisitTime)));

                        float bounceRate = total.getBounceCount() * 1.0f / total.getVisitCount();
                        total.setBounceRate(Float.parseFloat(decimalFormat.get().format(bounceRate)));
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

    private List<VisitorBaseSummarybydate> getUserBaseSummary(
            GetVisitorBaseTrendRequest getVisitorBaseTrendRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getVisitorBaseSummarySql = "select stat_date as stat_date,sum(uv) as uv from user_base_summary_bydate t ";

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
}
