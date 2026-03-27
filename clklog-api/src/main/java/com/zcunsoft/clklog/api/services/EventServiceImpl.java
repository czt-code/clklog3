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
import com.zcunsoft.clklog.api.cfg.ClklogApiSetting;
import com.zcunsoft.clklog.api.cfg.RedisConstsConfig;
import com.zcunsoft.clklog.api.constant.Constants;
import com.zcunsoft.clklog.api.models.enums.DataType;
import com.zcunsoft.clklog.api.models.enums.SortType;
import com.zcunsoft.clklog.api.models.event.*;
import com.zcunsoft.clklog.api.models.eventanalysis.enums.DimensionType;
import com.zcunsoft.clklog.api.models.user.LogUserSlim;
import com.zcunsoft.clklog.api.poi.DownloadLogEventDetailRequest;
import com.zcunsoft.clklog.api.repository.LogUserPropertyRepository;
import com.zcunsoft.clklog.api.utils.TimeUtils;
import com.zcunsoft.clklog.common.utils.ObjectMapperUtil;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EventServiceImpl implements IEventService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final NamedParameterJdbcTemplate clickHouseJdbcTemplate;

    private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    private final ClklogApiSetting clklogApiSetting;

    private final StringRedisTemplate redisTemplate;

    private final RedisConstsConfig redisConstsConfig;

    private final ObjectMapperUtil objectMapper;

    private final String eventJsonStorage = "json";

    @Resource
    private LogUserPropertyRepository logUserPropertyRepository;

    private final EventStorage eventStorage;

    public EventServiceImpl(NamedParameterJdbcTemplate clickHouseJdbcTemplate, ClklogApiSetting clklogApiSetting, EventStorage eventStorage, StringRedisTemplate redisTemplate, RedisConstsConfig redisConstsConfig, ObjectMapperUtil objectMapper) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.clklogApiSetting = clklogApiSetting;
        this.eventStorage = eventStorage;
        this.redisTemplate = redisTemplate;
        this.redisConstsConfig = redisConstsConfig;
        this.objectMapper = objectMapper;
    }

    private static final ThreadLocal<DecimalFormat> decimalFormat = ThreadLocal.withInitial(() -> new DecimalFormat("0.####"));

    @Override
    public GetEventListPageResponse getEventList(GetEventListPageRequest getEventListPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();

        String getCountSql = "select countDistinct(IFNULL(t.event_group_name, ''),t.event_name,t.event_display_name)  from v_log_event_property t where project_name=:project_name and event_name<>'"
                + Constants.PLACEHOLDER_EVENT_NAME + "'";
        String leftTable = "select event_group_name,event_name,event_display_name,event_order_num from v_log_event_property where project_name=:project_name and event_name<>'"
                + Constants.PLACEHOLDER_EVENT_NAME + "'";
        String rightTable = "select event_name ,count(1) as pv,countDistinct(user_id) as uv from " + getEventStorageTable(getEventListPageRequest.getProjectName()) + " where stat_date>=:starttime and stat_date<=:endtime";

        if (StringUtils.isNotBlank(getEventListPageRequest.getGroupName())) {
            leftTable += " and event_group_name=:event_group_name";
            getCountSql += " and event_group_name=:event_group_name";
            paramMap.addValue("event_group_name", getEventListPageRequest.getGroupName());
        }
        if (StringUtils.isNotBlank(getEventListPageRequest.getEventName())) {
            leftTable += " and (event_name like :event_name or event_display_name like :event_name)";
            getCountSql += " and (event_name like :event_name or event_display_name like :event_name)";
            rightTable += " and event_name = :event_name_1";
            paramMap.addValue("event_name", "%" + getEventListPageRequest.getEventName() + "%");
            paramMap.addValue("event_name_1", getEventListPageRequest.getEventName());
        }
        leftTable += " group by event_group_name,event_name,event_display_name,event_order_num";

        Timestamp startTime = transformFilterTime(getEventListPageRequest.getStartTime(), true, DimensionType.day.getValue());
        paramMap.addValue("starttime", this.yMdFORMAT.get().format(startTime));

        Timestamp endTime = transformFilterTime(getEventListPageRequest.getEndTime(), false, DimensionType.day.getValue());
        paramMap.addValue("endtime", this.yMdFORMAT.get().format(endTime));

        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            rightTable += " and project_name=:project_name";
        }
        paramMap.addValue("project_name", getEventListPageRequest.getProjectName());
        rightTable += " group by event_name";

        String getListSql = "select t.event_group_name as event_group_name,t.event_name as event_name,t.event_display_name as event_display_name,t2.pv as pv,t2.uv as uv from ";
        getListSql += "(" + leftTable + ") t left join ";
        getListSql += "(" + rightTable + ") t2 ";
        getListSql += " on t.event_name=t2.event_name ";

        String sortSql = SortType.getSortSql(SortType.EventList, getEventListPageRequest.getSortName(),
                getEventListPageRequest.getSortOrder());
        getListSql += sortSql;
        getListSql += " limit " + (getEventListPageRequest.getPageNum() - 1) * getEventListPageRequest.getPageSize()
                + "," + getEventListPageRequest.getPageSize();
        List<Event> eventList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<Event>(Event.class));

        logger.info(getListSql);
        logger.info(getCountSql);

        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);
        GetEventListPageResponse response = new GetEventListPageResponse();
        GetEventListPageResponseData responseData = new GetEventListPageResponseData();
        for (Event event : eventList) {
            if (event.getPv() > 0) {
                float avgPv = event.getPv() * 1.0f / event.getUv();
                event.setAvgPv(Float.parseFloat(decimalFormat.get().format(avgPv)));
            }
        }
        responseData.setRows(eventList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    @Override
    public GetEventDetailPageResponseData getEventDetailList(GetEventDetailPageRequest getEventDetailPageRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String table = getEventStorageTable(getEventDetailPageRequest.getProjectName());
        String getListSql = "select event_name, log_id, formatDateTime(t2.log_time,'%F %T') as log_time,user_id";

        List<Property> propertyList = new ArrayList<>();
        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            getListSql += ",toString(t2.event_prop) as event_prop";
        } else {
            propertyList = getPropertyListByEventName(getEventDetailPageRequest.getProjectName(), getEventDetailPageRequest.getEventName());
            getListSql += buildSelectPropColumn(propertyList);
        }
        getListSql += " from " + table + " t2";
        String getCountSql = "select count(1) from " + table + " t2 ";
        String where = "";
        where = buildEventProjectNameFilter(getEventDetailPageRequest.getProjectName(), paramMap, where);
        where = buildEventNameFilter(getEventDetailPageRequest.getEventName(), paramMap, where);
        where = buildStatDateStartFilter(getEventDetailPageRequest.getStartTime(), paramMap, where);
        where = buildStatDateEndFilter(getEventDetailPageRequest.getEndTime(), paramMap, where);
        where = buildUserIdFilter(getEventDetailPageRequest.getUserId(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
            getCountSql += " where " + where.substring(4);
        }
        getListSql += " order by t2.log_time asc limit "
                + (getEventDetailPageRequest.getPageNum() - 1) * getEventDetailPageRequest.getPageSize() + ","
                + getEventDetailPageRequest.getPageSize();
        Long total = clickHouseJdbcTemplate.queryForObject(getCountSql, paramMap, Long.class);
        GetEventDetailPageResponseData responseData = new GetEventDetailPageResponseData();
        List<EventDetail> eventDetailList = new ArrayList<>();

        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            eventDetailList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                    new BeanPropertyRowMapper<EventDetail>(EventDetail.class));
        } else {
            List<Map<String, Object>> eventDetailMap = clickHouseJdbcTemplate.queryForList(getListSql, paramMap);

            for (Map<String, Object> eventDetailMapItem : eventDetailMap) {
                EventDetail eventDetail = new EventDetail();
                eventDetail.setUserId(eventDetailMapItem.get("user_id").toString());
                eventDetail.setLogTime(Timestamp.valueOf(eventDetailMapItem.get("log_time").toString()));
                eventDetail.setLogId(eventDetailMapItem.get("log_id").toString());
                eventDetail.setEventName(eventDetailMapItem.get("event_name").toString());
                HashMap<String, Object> eventPropMap = new HashMap<>();
                for (Property property : propertyList) {
                    eventPropMap.put(property.getName(), eventDetailMapItem.get(buildField(property.getName())));
                    if (property.isCommon()) {
                        eventPropMap.put(property.getName(), eventDetailMapItem.get(buildField(property.getName())));
                    } else {
                        if (property.getEventMap().containsKey(eventDetail.getEventName())) {
                            eventPropMap.put(property.getName(), eventDetailMapItem.get(buildField(property.getName())));
                        }
                    }
                }
                String eventProp = "{}";
                try {
                    eventProp = objectMapper.writeValueAsString(eventPropMap);
                } catch (JsonProcessingException e) {

                }
                eventDetail.setEventProp(eventProp);
                eventDetailList.add(eventDetail);
            }
        }
        List<String> userIdList = eventDetailList.stream().map(EventDetail::getUserId).distinct().collect(Collectors.toList());
        List<LogUserSlim> logUserSlimList = getUserPropByUserId(getEventDetailPageRequest.getProjectName(), userIdList);
        for (EventDetail eventDetail : eventDetailList) {
            Optional<LogUserSlim> optionalLogUserSlim = logUserSlimList.stream().filter(f -> f.getUserId().equalsIgnoreCase(eventDetail.getUserId())).findAny();
            optionalLogUserSlim.ifPresent(logUserSlim -> eventDetail.setUserProp(logUserSlim.getUserProp()));
        }
        responseData.setRows(eventDetailList);
        responseData.setTotal(total);
        return responseData;
    }

    @Override
    public GetEventDetailPageResponseData getEventDetailListExport(
            DownloadLogEventDetailRequest downloadLogEventDetailRequest) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String table = getEventStorageTable(downloadLogEventDetailRequest.getProjectName());
        String getListSql = "select event_name, formatDateTime(t2.log_time,'%F %T')  as log_time,user_id";

        List<Property> propertyList = new ArrayList<>();
        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            getListSql += ",toString(t2.event_prop) as event_prop";
        } else {
            propertyList = getPropertyListByEventName(downloadLogEventDetailRequest.getProjectName(), downloadLogEventDetailRequest.getEventName());
            getListSql += buildSelectPropColumn(propertyList);
        }
        getListSql += " from " + table + " t2";

        String where = "";
        where = buildEventProjectNameFilter(downloadLogEventDetailRequest.getProjectName(), paramMap, where);
        where = buildEventNameFilter(downloadLogEventDetailRequest.getEventName(), paramMap, where);
        where = buildStatDateStartFilter(downloadLogEventDetailRequest.getStartTime(), paramMap, where);
        where = buildStatDateEndFilter(downloadLogEventDetailRequest.getEndTime(), paramMap, where);
        where = buildEventPropertyValueFilter(downloadLogEventDetailRequest.getPropertyValue(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            getListSql += " where " + where.substring(4);
        }
        getListSql += " order by t2.log_time asc";

        List<EventDetail> eventDetailList = new ArrayList<>();

        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            eventDetailList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                    new BeanPropertyRowMapper<EventDetail>(EventDetail.class));
        } else {
            List<Map<String, Object>> eventDetailMap = clickHouseJdbcTemplate.queryForList(getListSql, paramMap);

            for (Map<String, Object> eventDetailMapItem : eventDetailMap) {
                EventDetail eventDetail = new EventDetail();
                eventDetail.setUserId(eventDetailMapItem.get("user_id").toString());
                eventDetail.setLogTime(Timestamp.valueOf(eventDetailMapItem.get("log_time").toString()));
                eventDetail.setEventName(eventDetailMapItem.get("event_name").toString());
                HashMap<String, Object> eventPropMap = new HashMap<>();
                for (Property property : propertyList) {
                    if (property.isCommon()) {
                        eventPropMap.put(property.getName(), eventDetailMapItem.get(buildField(property.getName())));
                    } else {
                        if (property.getEventMap().containsKey(eventDetail.getEventName())) {
                            eventPropMap.put(property.getName(), eventDetailMapItem.get(buildField(property.getName())));
                        }
                    }
                }
                String eventProp = "{}";
                try {
                    eventProp = objectMapper.writeValueAsString(eventPropMap);
                } catch (JsonProcessingException e) {

                }
                eventDetail.setEventProp(eventProp);
                eventDetailList.add(eventDetail);
            }
        }

        GetEventDetailPageResponseData responseData = new GetEventDetailPageResponseData();
        responseData.setRows(eventDetailList);
        responseData.setHeads(new ArrayList<>());
        return responseData;
    }

    @Override
    public List<EventPropertySim> getEventPropertyList(String projectName, String eventName) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getPropertyListSql = "select t.property_name as property_name,t.property_display_name as property_display_name,t.property_data_type as property_data_type,t.property_precisions as property_precisions"
                + " from v_log_event_property t";
        String where = " and t.display = true ";

        if (StringUtils.isBlank(projectName)) {
            projectName = clklogApiSetting.getProjectName();
        }
        where += " and t.project_name=:project_name";
        paramMap.addValue("project_name", projectName);

        if (StringUtils.isNotBlank(eventName)) {
            where += " and (t.event_name = :event_name or t.event_name = '" + Constants.PLACEHOLDER_EVENT_NAME + "')";
            paramMap.addValue("event_name", eventName);
        }
        getPropertyListSql += " where " + where.substring(4);

        List<EventPropertySim> heads = clickHouseJdbcTemplate.query(
                getPropertyListSql + " ORDER BY t.event_id, t.property_order_num", paramMap,
                new BeanPropertyRowMapper<EventPropertySim>(EventPropertySim.class));
        return heads;
    }

    @Override
    public GetEventDetailTrendResponse getEventDetailTrend(GetEventDetailTrendRequest getEventDetailTrendRequest) {
        String table = getEventStorageTable(getEventDetailTrendRequest.getProjectName());
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        String getListSql = "select t2.stat_date as stat_date,count(1) as pv,countDistinct(user_id) as uv from " + table + " t2";
        String where = "";
        where = buildEventProjectNameFilter(getEventDetailTrendRequest.getProjectName(), paramMap, where);
        where = buildEventNameFilter(getEventDetailTrendRequest.getEventName(), paramMap, where);
        where = buildStatDateStartFilter(getEventDetailTrendRequest.getStartTime(), paramMap, where);
        where = buildStatDateEndFilter(getEventDetailTrendRequest.getEndTime(), paramMap, where);
        if (StringUtils.isNotBlank(where)) {
            where = where.substring(4);
            getListSql += " where  " + where;
        }
        getListSql += " group by t2.stat_date order by t2.stat_date ";
        List<EventDetailTrend> eventDetailTrendList = clickHouseJdbcTemplate.query(getListSql, paramMap,
                new BeanPropertyRowMapper<EventDetailTrend>(EventDetailTrend.class));
        Timestamp startTime = transformFilterTime(getEventDetailTrendRequest.getStartTime(), true,
                getEventDetailTrendRequest.getTimeType());
        Timestamp endTime = transformFilterTime(getEventDetailTrendRequest.getEndTime(), false,
                getEventDetailTrendRequest.getTimeType());
        List<EventFlow> eventFlowList = null;
        if (DimensionType.day.getValue().equalsIgnoreCase(getEventDetailTrendRequest.getTimeType())) {
            eventFlowList = getEventDetailTrendByDate(eventDetailTrendList, startTime, endTime);
        } else if (DimensionType.week.getValue().equalsIgnoreCase(getEventDetailTrendRequest.getTimeType())) {
            eventFlowList = getEventDetailTrendByWeek(eventDetailTrendList, startTime, endTime);
        } else if (DimensionType.month.getValue().equalsIgnoreCase(getEventDetailTrendRequest.getTimeType())) {
            eventFlowList = getEventDetailTrendByMonth(eventDetailTrendList, startTime, endTime);
        }
        GetEventDetailTrendResponse response = new GetEventDetailTrendResponse();
        response.setData(eventFlowList);
        return response;
    }

    @Override
    public GetLogEventPageResponse getLogEventList(GetLogEventPageRequest getLogEventPageRequest) {
        String table = getEventStorageTable(getLogEventPageRequest.getProjectName());
        String getListSql = "select formatDateTime(log_time,'%F %T') as log_time";

        List<Property> propertyList = new ArrayList<>();
        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            getListSql += ",toString(event_prop) as event_prop";
        } else {
            propertyList = getPropertyListByEventName(getLogEventPageRequest.getProjectName(), getLogEventPageRequest.getEventName());
            getListSql += buildSelectPropColumn(propertyList);
        }
        getListSql += ", event_name, stat_date, user_id from " + table;
        String getTotalSql = "select count(1) from " + table;
        String where = "";
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            where = " and project_name = :project_name";
            paramMap.addValue("project_name", getLogEventPageRequest.getProjectName());
        }
        where += " and stat_date >= :starttime and stat_date <= :endtime";
        String eventName = "";
        if (StringUtils.isNotBlank(getLogEventPageRequest.getEventName())) {
            eventName = getLogEventPageRequest.getEventName();
            where += " and event_name = :event_name";
            paramMap.addValue("event_name", eventName);
        }

        Timestamp startTime = transformFilterTime(getLogEventPageRequest.getStartTime(), true, DimensionType.day.getValue());
        paramMap.addValue("starttime", this.yMdFORMAT.get().format(startTime));

        Timestamp endTime = transformFilterTime(getLogEventPageRequest.getEndTime(), false, DimensionType.day.getValue());
        paramMap.addValue("endtime", this.yMdFORMAT.get().format(endTime));

        String eventProp = "";
        if (StringUtils.isNotBlank(getLogEventPageRequest.getPropertyValue()) && eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            eventProp = getLogEventPageRequest.getPropertyValue();
            where += " and isNotNull(event_prop.`" + eventProp.replaceAll("(;|-)", "") + "`)";
        }

        paramMap.addValue("offset", (getLogEventPageRequest.getPageNum() - 1) * getLogEventPageRequest.getPageSize());
        paramMap.addValue("pagesize", getLogEventPageRequest.getPageSize());
        getListSql += " where " + where.substring(4);
        getListSql += " order by log_time desc limit :offset, :pagesize";
        getTotalSql += " where " + where.substring(4);
        List<LogEventData> logEventList = new ArrayList<>();

        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            logEventList = clickHouseJdbcTemplate.query(getListSql, paramMap, new BeanPropertyRowMapper<LogEventData>(LogEventData.class));
        } else {
            List<Map<String, Object>> eventDetailMap = clickHouseJdbcTemplate.queryForList(getListSql, paramMap);

            for (Map<String, Object> eventDetailMapItem : eventDetailMap) {
                LogEventData logEventData = new LogEventData();
                logEventData.setUserId(eventDetailMapItem.get("user_id").toString());
                logEventData.setLogTime(Timestamp.valueOf(eventDetailMapItem.get("log_time").toString()));
                logEventData.setEventName(eventDetailMapItem.get("event_name").toString());
                HashMap<String, Object> eventPropMap = new HashMap<>();
                for (Property property : propertyList) {
                    if (property.isCommon()) {
                        eventPropMap.put(property.getName(), eventDetailMapItem.get(buildField(property.getName())));
                    } else {
                        if (property.getEventMap().containsKey(logEventData.getEventName())) {
                            eventPropMap.put(property.getName(), eventDetailMapItem.get(buildField(property.getName())));
                        }
                    }
                }
                String eventPropStr = "{}";
                try {
                    eventPropStr = objectMapper.writeValueAsString(eventPropMap);
                } catch (JsonProcessingException e) {

                }
                logEventData.setEventProp(eventPropStr);
                logEventList.add(logEventData);
            }
        }

        List<Event> eventList = getEventByProjectName(getLogEventPageRequest.getProjectName());

        Long total = clickHouseJdbcTemplate.queryForObject(getTotalSql, paramMap, Long.class);

        List<String> userIdList = logEventList.stream().map(LogEventData::getUserId).distinct().collect(Collectors.toList());
        List<LogUserSlim> logUserSlimList = getUserPropByUserId(getLogEventPageRequest.getProjectName(), userIdList);
        for (LogEventData logEventData : logEventList) {
            Optional<Event> optionalEvent = eventList.stream().filter(f -> f.getEventName().equalsIgnoreCase(logEventData.getEventName())).findAny();
            optionalEvent.ifPresent(event -> logEventData.setEventDisplayName(event.getEventDisplayName()));

            Optional<LogUserSlim> optionalLogUserSlim = logUserSlimList.stream().filter(f -> f.getUserId().equalsIgnoreCase(logEventData.getUserId())).findAny();
            optionalLogUserSlim.ifPresent(logUserSlim -> logEventData.setUserProp(logUserSlim.getUserProp()));
        }
        GetLogEventPageResponse response = new GetLogEventPageResponse();
        GetLogEventPageResponseData responseData = new GetLogEventPageResponseData();
        responseData.setRows(logEventList);
        responseData.setTotal(total);
        response.setData(responseData);
        return response;
    }

    private List<Event> getEventByProjectName(String projectName) {
        MapSqlParameterSource paramMap = new MapSqlParameterSource();
        paramMap.addValue("project_name", projectName);

        List<Event> eventList = clickHouseJdbcTemplate.query("select distinct event_name,event_display_name from v_log_event_property where project_name = :project_name", paramMap, new BeanPropertyRowMapper<Event>(Event.class));
        return eventList;
    }

    private List<LogUserSlim> getUserPropByUserId(String projectName, List<String> userIdList) {
        List<LogUserSlim> logUserSlimList = new ArrayList<>();
        if (!userIdList.isEmpty()) {
            String sql = "select user_id,toString(argMax(user_prop,flush_time)) as user_prop from " + getUserStorageTable(projectName);
            String where = "";
            MapSqlParameterSource paramMap = new MapSqlParameterSource();
            if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
                where += " and project_name=:project_name";
                paramMap.addValue("project_name", projectName);
            }
            where += " and user_id in (:user_ids)";
            paramMap.addValue("user_ids", userIdList);
            sql += " where " + where.substring(4) + " group by user_id";
            logUserSlimList = clickHouseJdbcTemplate.query(sql, paramMap, new BeanPropertyRowMapper<LogUserSlim>(LogUserSlim.class));
        }
        return logUserSlimList;
    }

    /**
     * 按日获取事件流量趋势
     *
     * @param eventDetailTrendList 事件详情趋势
     * @param startTime            开始日期
     * @param endTime              结束日期
     * @return 事件流量趋势
     */
    public List<EventFlow> getEventDetailTrendByDate(List<EventDetailTrend> eventDetailTrendList, Timestamp startTime,
                                                     Timestamp endTime) {
        List<EventFlow> eventFlowList = new ArrayList<>();

        Timestamp tmpTime = startTime;
        do {
            EventFlow eventFlow = new EventFlow();
            eventFlow.setStatTime(this.yMdFORMAT.get().format(tmpTime));
            Timestamp statDate = tmpTime;
            Optional<EventDetailTrend> optionalEventDetailTrend = eventDetailTrendList.stream()
                    .filter(f -> f.getStatDate().equals(statDate)).findAny();
            if (optionalEventDetailTrend.isPresent()) {
                EventDetailTrend eventDetailTrend = optionalEventDetailTrend.get();
                eventFlow.setPv(eventDetailTrend.getPv());
                eventFlow.setUv(eventDetailTrend.getUv());
            }
            eventFlowList.add(eventFlow);
            tmpTime = new Timestamp(tmpTime.getTime() + DateUtils.MILLIS_PER_DAY);
        } while (tmpTime.getTime() <= endTime.getTime());
        return eventFlowList;
    }

    public List<EventFlow> getEventDetailTrendByWeek(List<EventDetailTrend> eventDetailTrendList, Timestamp startTime,
                                                     Timestamp endTime) {
        List<EventFlow> trendList = new ArrayList<>();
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

            EventFlow eventFlow = new EventFlow();
            String statTime = yMdFORMAT.get().format(new Timestamp(weekframe[0]));
            if (weekframe[1] != weekframe[0]) {
                statTime += " ~ " + yMdFORMAT.get().format(new Timestamp(weekframe[1]));
            }
            eventFlow.setStatTime(statTime);
            eventFlow.setPv(0L);
            eventFlow.setUv(0L);

            for (int i = j; i < eventDetailTrendList.size(); i++) {
                EventDetailTrend eventDetailTrend = eventDetailTrendList.get(i);
                Timestamp statDate = eventDetailTrend.getStatDate();
                long lStatDate = statDate.getTime();
                if (lStatDate >= weekframe[0] && lStatDate <= weekframe[1]) {
                    eventFlow.setPv(eventFlow.getPv() + eventDetailTrend.getPv());
                    eventFlow.setUv(eventFlow.getUv() + eventDetailTrend.getUv());
                    j++;
                }
                if (lStatDate > weekframe[1]) {
                    break;
                }
            }
            trendList.add(eventFlow);
            tmpTime = new Timestamp(weekframe[1] + DateUtils.MILLIS_PER_DAY);
        } while (tmpTime.getTime() <= endTime.getTime());
        return trendList;
    }

    public List<EventFlow> getEventDetailTrendByMonth(List<EventDetailTrend> eventDetailTrendList, Timestamp startTime,
                                                      Timestamp endTime) {
        List<EventFlow> trendList = new ArrayList<>();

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

            EventFlow eventFlow = new EventFlow();
            String statTime = yMdFORMAT.get().format(new Timestamp(monthframe[0]));
            if (monthframe[1] != monthframe[0]) {
                statTime += " ~ " + yMdFORMAT.get().format(new Timestamp(monthframe[1]));
            }
            eventFlow.setStatTime(statTime);
            eventFlow.setPv(0L);
            eventFlow.setUv(0L);

            for (int i = j; i < eventDetailTrendList.size(); i++) {
                EventDetailTrend eventDetailTrend = eventDetailTrendList.get(i);
                Timestamp statDate = eventDetailTrend.getStatDate();
                long lStatDate = statDate.getTime();
                if (lStatDate >= monthframe[0] && lStatDate <= monthframe[1]) {
                    eventFlow.setPv(eventFlow.getPv() + eventDetailTrend.getPv());
                    eventFlow.setUv(eventFlow.getUv() + eventDetailTrend.getUv());
                    j++;
                }
                if (lStatDate > monthframe[1]) {
                    break;
                }
            }

            trendList.add(eventFlow);
            tmpTime = new Timestamp(monthframe[1] + DateUtils.MILLIS_PER_DAY);
        } while (tmpTime.getTime() <= endTime.getTime());
        return trendList;
    }

    @Override
    public List<EventPropertySim> getUserPropertyList(String projectName) {
        return logUserPropertyRepository.findByProjectNameOrderByPropertyOrderNum(projectName).stream()
                .filter(c -> BooleanUtils.isTrue(c.getDisplay())).map(p -> {
                    EventPropertySim o = new EventPropertySim();
                    o.setPropertyDataType(p.getPropertyDataType());
                    o.setPropertyDisplayName(p.getPropertyDisplayName());
                    o.setPropertyName(p.getPropertyName());
                    o.setPropertyPrecisions(p.getPropertyPrecisions());
                    return o;
                }).collect(Collectors.toList());
    }


    private String buildEventProjectNameFilter(String projectName, MapSqlParameterSource paramMap, String where) {
        if ((eventJsonStorage).equalsIgnoreCase(eventStorage.type())) {
            if (StringUtils.isBlank(projectName)) {
                projectName = clklogApiSetting.getProjectName();
            }
            where += " and t2.project_name=:project_name";
            paramMap.addValue("project_name", projectName);
            return where;
        } else {
            return where;
        }
    }

    private String buildEventNameFilter(String eventName, MapSqlParameterSource paramMap, String where) {
        if (StringUtils.isNotBlank(eventName)) {
            where += " and t2.event_name=:event_name";
            paramMap.addValue("event_name", eventName);
        }
        return where;
    }

    private String buildEventPropertyValueFilter(String propertyValue, MapSqlParameterSource paramMap, String where) {
        if (StringUtils.isNotBlank(propertyValue)) {
            where += " and  toString(t2.event_prop) like :event_prop";
            paramMap.addValue("event_prop", "%" + propertyValue + "%");
        }
        return where;
    }

    private String buildUserIdFilter(String user_id, MapSqlParameterSource paramMap, String where) {
        if (StringUtils.isNotBlank(user_id)) {
            where += " and t2.user_id = :user_id";
            paramMap.addValue("user_id", user_id);
        }
        return where;
    }

    private String buildStatDateEndFilter(Timestamp _endTime, MapSqlParameterSource paramMap, String where) {
        return buildStatDateEndFilter(_endTime, paramMap, where, DimensionType.day.getValue());
    }

    private String buildStatDateEndFilter(Timestamp _endTime, MapSqlParameterSource paramMap, String where,
                                          String timeType) {
        Timestamp endTime = transformFilterTime(_endTime, false, timeType);
        where += " and t2.stat_date<=:endtime";
        paramMap.addValue("endtime", this.yMdFORMAT.get().format(endTime));
        return where;
    }

    private String buildStatDateStartFilter(Timestamp _startTime, MapSqlParameterSource paramMap, String where) {
        return buildStatDateStartFilter(_startTime, paramMap, where, DimensionType.day.getValue());
    }

    private String buildStatDateStartFilter(Timestamp _startTime, MapSqlParameterSource paramMap, String where,
                                            String timeType) {
        Timestamp startTime = transformFilterTime(_startTime, true, timeType);
        where += " and t2.stat_date>=:starttime";
        paramMap.addValue("starttime", this.yMdFORMAT.get().format(startTime));
        return where;
    }

    private Timestamp transformFilterTime(Timestamp time, boolean isStart, String timeType) {
        Timestamp now = TimeUtils.getToday();
        Timestamp timestamp = now;
        if (DimensionType.week.getValue().equalsIgnoreCase(timeType)) {
            long[] weekframe = TimeUtils.getCurrentWeekTimeFrame(now);
            if (isStart) {
                timestamp = new Timestamp(weekframe[0]);
            } else {
                timestamp = new Timestamp(weekframe[1]);
            }
        } else if (DimensionType.month.getValue().equalsIgnoreCase(timeType)) {

            long[] monthframe = TimeUtils.getCurrentMonthTimeFrame(now);
            if (isStart) {
                timestamp = new Timestamp(monthframe[0]);
            } else {
                timestamp = new Timestamp(monthframe[1]);
            }
        } else if ("year".equalsIgnoreCase(timeType)) {
            long[] monthframe = TimeUtils.getCurrentYearTimeFrame(now);
            if (isStart) {
                timestamp = new Timestamp(monthframe[0]);
            } else {
                timestamp = new Timestamp(monthframe[1]);
            }
        }

        if (timestamp.getTime() > now.getTime()) {
            timestamp = now;
        }

        if (time != null) {
            timestamp = time;
            if (time.getTime() > now.getTime()) {
                timestamp = now;
            }
        }
        return timestamp;
    }

    private String getEventStorageTable(String projectName) {
        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            return "log_event";
        } else {
            return "`log_event_" + projectName + "`";
        }
    }

    private String getUserStorageTable(String projectName) {
        if (eventJsonStorage.equalsIgnoreCase(eventStorage.type())) {
            return "log_user";
        } else {
            return "`log_user_" + projectName + "`";
        }
    }

    private String buildField(String field) {
        return field;
    }

    private String buildSelectPropColumn(List<Property> propertyList) {


        StringBuilder sbSelect = new StringBuilder();
        for (Property property : propertyList) {
            String _field = buildField(property.getName());
            if (property.getDataType().equalsIgnoreCase(DataType.DateTime.getName())) {
                sbSelect.append(",").append("if(`").append(_field).append("` is null,NULL,formatDateTime(`").append(_field).append("`,'%F %T')) as `").append(_field).append("`");
            } else if (property.getDataType().equalsIgnoreCase(DataType.List.getName())) {
                sbSelect.append(",").append("if(`").append(_field).append("` is null,'[]',toString(`").append(_field).append("`)) as `").append(_field).append("`");
            } else {
                sbSelect.append(",`").append(_field).append("`");
            }
        }
        return sbSelect.toString();
    }

    private List<Property> getPropertyListByEventName(String projectName, String eventName) {
        List<Property> propertyList = new ArrayList<>();
        Map<Object, Object> commonPropMap = redisTemplate.opsForHash().entries(redisConstsConfig.getEventCommonPropMapKey() + "_" + projectName);
        for (Map.Entry<Object, Object> item : commonPropMap.entrySet()) {
            Property property = new Property();
            property.setName(item.getKey().toString());
            property.setDataType(item.getValue().toString());
            property.setCommon(true);
            propertyList.add(property);
        }
        if (StringUtils.isNotBlank(eventName)) {
            Map<Object, Object> extendPropMap = redisTemplate.opsForHash().entries(redisConstsConfig.getEventExtendPropMapKey() + "_" + projectName);
            for (Map.Entry<Object, Object> item : extendPropMap.entrySet()) {
                String[] keyPair = item.getKey().toString().split(",", -1);
                String key = keyPair[0];
                if (eventName.equalsIgnoreCase(key)) {
                    Property property = new Property();
                    property.setName(keyPair[1]);
                    property.setDataType(item.getValue().toString());
                    property.setEventMap(new HashMap<>());
                    property.getEventMap().put(eventName, eventName);
                    property.setCommon(false);
                    propertyList.add(property);
                }
            }
        } else {
            HashMap<String, Property> propMap = new HashMap<>();
            Map<Object, Object> extendPropMap = redisTemplate.opsForHash().entries(redisConstsConfig.getEventExtendPropMapKey() + "_" + projectName);
            for (Map.Entry<Object, Object> item : extendPropMap.entrySet()) {
                String[] keyPair = item.getKey().toString().split(",", -1);
                if (propMap.containsKey(keyPair[1])) {
                    propMap.get(keyPair[1]).getEventMap().put(keyPair[0], keyPair[0]);
                } else {
                    Property property = new Property();
                    property.setName(keyPair[1]);
                    property.setDataType(item.getValue().toString());
                    property.setEventMap(new HashMap<>());
                    property.getEventMap().put(keyPair[0], keyPair[0]);
                    property.setCommon(false);
                    propMap.put(keyPair[1], property);
                }
            }
            propertyList.addAll(propMap.values().stream().collect(Collectors.toList()));
        }
        return propertyList;
    }
}
