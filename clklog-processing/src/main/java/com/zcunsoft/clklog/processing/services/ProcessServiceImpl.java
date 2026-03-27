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

package com.zcunsoft.clklog.processing.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.*;
import com.ip2location.IP2Location;
import com.ip2location.IPResult;
import com.zcunsoft.clklog.processing.cfg.ProcessingSetting;
import com.zcunsoft.clklog.processing.cfg.RedisConstsConfig;
import com.zcunsoft.clklog.processing.handlers.ConstsDataHolder;
import com.zcunsoft.clklog.processing.model.*;
import com.zcunsoft.clklog.processing.model.enums.DataType;
import com.zcunsoft.clklog.processing.model.enums.ProfileType;
import com.zcunsoft.clklog.processing.model.enums.SaveActionType;
import com.zcunsoft.clklog.processing.util.ExtractUtil;
import com.zcunsoft.clklog.processing.util.ObjectMapperUtil;
import com.zcunsoft.clklog.processing.util.TimeUtils;
import nl.basjes.parse.useragent.AbstractUserAgentAnalyzer;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.validator.routines.InetAddressValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * 接收服务.
 */
@Service
public class ProcessServiceImpl implements IProcessService {

    /**
     * IP地址校验器.
     */
    private final InetAddressValidator validator = InetAddressValidator.getInstance();

    /**
     * 缓存.
     */
    private final ConstsDataHolder constsDataHolder;

    /**
     * 服务日志工具.
     */
    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * json工具.
     */
    private final ObjectMapperUtil objectMapper;

    /**
     * redis template.
     */
    private final StringRedisTemplate queueRedisTemplate;

    /**
     * UA分析器.
     */
    private final AbstractUserAgentAnalyzer userAgentAnalyzer;

    /**
     * IPV4库.
     */
    private final IP2Location locIpV4 = new IP2Location();

    /**
     * IPV6库.
     */
    private final IP2Location locIpV6 = new IP2Location();

    /**
     * Clickhouse JdbcTemplate.
     */
    private final JdbcTemplate clickHouseJdbcTemplate;

    /**
     * 项目配置模型 TypeReference.
     */
    private final TypeReference<HashMap<String, ProjectSetting>> htProjectSettingTypeReference = new TypeReference<HashMap<String, ProjectSetting>>() {
    };

    private final TypeReference<RawMessage> rawMessageTypeReference = new TypeReference<RawMessage>() {
    };


    /**
     * 接收服务配置.
     */
    private final ProcessingSetting serverSettings;

    /**
     * redis常量配置.
     */
    private final RedisConstsConfig redisConstsConfig;

    /**
     * 年月日时分秒(yyyy-MM-dd HH:mm:ss)格式化工具
     */
    private final ThreadLocal<DateFormat> yMdHmsFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    /**
     * 年月日(yyyy-MM-dd)格式化工具
     */
    private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    /**
     * 初始化.
     *
     * @param constsDataHolder       the consts data holder
     * @param objectMapper           the object mapper
     * @param queueRedisTemplate     the queue redis template
     * @param userAgentAnalyzer      the user agent analyzer
     * @param clickHouseJdbcTemplate the click house jdbc template
     * @param serverSettings         the server settings
     * @param redisConstsConfig      the redis consts config
     */
    public ProcessServiceImpl(ConstsDataHolder constsDataHolder, ObjectMapperUtil objectMapper, StringRedisTemplate queueRedisTemplate, AbstractUserAgentAnalyzer userAgentAnalyzer, JdbcTemplate clickHouseJdbcTemplate, ProcessingSetting serverSettings, RedisConstsConfig redisConstsConfig) {
        this.objectMapper = objectMapper;
        this.queueRedisTemplate = queueRedisTemplate;
        this.userAgentAnalyzer = userAgentAnalyzer;
        this.constsDataHolder = constsDataHolder;
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.serverSettings = serverSettings;
        this.redisConstsConfig = redisConstsConfig;

        /* 加载IP2Location的IPV4库 */
        String binIpV4file = getResourcePath() + File.separator + "iplib" + File.separator + "IP2LOCATION-LITE-DB3.BIN";
        try {
            locIpV4.Open(binIpV4file, true);
        } catch (IOException e) {
            logger.error("load ipv4file error " + e.getMessage());
        }
        /* 加载IP2Location的IPV6库 */
        String binIpV6file = getResourcePath() + File.separator + "iplib" + File.separator + "IP2LOCATION-LITE-DB3.IPV6.BIN";
        try {
            locIpV6.Open(binIpV6file, true);
        } catch (IOException e) {
            logger.error("load ipv6file error " + e.getMessage());
        }
    }

    /**
     * @param clientIp 客户端IP
     * @return 地域信息
     */
    @Override
    public Region analysisRegionFromIp(String clientIp) {
        Region region = new Region();
        region.setClientIp(clientIp);
        String regionInfo = (String) queueRedisTemplate.opsForHash().get(redisConstsConfig.getClientIpRegionHashKey(), clientIp);
        if (regionInfo == null) {
            /* redis里没有clientIp的信息,则从IP库分析 */
            region = analysisRegionFromIpBaseOnIp2Loc(clientIp);
            if (region != null) {
                region = ExtractUtil.translateRegion(region, constsDataHolder.getHtForCity());
                String sbRegion = region.getClientIp() + "," + region.getCountry() + "," + region.getProvince() + "," + region.getCity();
                queueRedisTemplate.opsForHash().put(redisConstsConfig.getClientIpRegionHashKey(), region.getClientIp(), sbRegion);
            }
        } else {
            String[] regionArr = regionInfo.split(",", -1);
            if (regionArr.length == 4) {
                region.setCountry(regionArr[1]);
                region.setProvince(regionArr[2]);
                region.setCity(regionArr[3]);
            }
        }
        return region;
    }

    /**
     * @param clientIp 客户端IP
     * @return 地域信息
     */
    @Override
    public Region analysisRegionFromIpBaseOnIp2Loc(String clientIp) {
        IPResult rec = null;
        if (validator.isValidInet4Address(clientIp)) {
            rec = analysisIp(true, clientIp);
        } else if (validator.isValidInet6Address(clientIp)) {
            rec = analysisIp(false, clientIp);
        }
        Region region = null;
        if (rec != null && "OK".equalsIgnoreCase(rec.getStatus())) {
            String country = rec.getCountryShort().toLowerCase(Locale.ROOT);
            String province = rec.getRegion().toLowerCase(Locale.ROOT);
            String city = rec.getCity().toLowerCase(Locale.ROOT);
            if ("-".equalsIgnoreCase(country)) {
                country = "";
            }
            if ("-".equalsIgnoreCase(province)) {
                province = "";
            }
            if ("-".equalsIgnoreCase(city)) {
                city = "";
            }
            if (StringUtils.isNotBlank(country)) {
                if (country.equalsIgnoreCase("TW")) {
                    country = "cn";
                    province = "taiwan";
                }
                if (country.equalsIgnoreCase("hk")) {
                    country = "cn";
                    province = "hongkong";
                    city = "hongkong";
                }
                if (country.equalsIgnoreCase("mo")) {
                    country = "cn";
                    province = "macau";
                    city = "macau";
                }
            }
            region = new Region();
            region.setClientIp(clientIp);
            region.setCountry(country);
            region.setProvince(province);
            region.setCity(city);
        }
        return region;
    }


    /**
     * 用IP2Location库分析IP所属地域信息.
     *
     * @param isIpV4   是否IPV4
     * @param clientIp 客户端IP
     * @return IP分析结果 ip result
     */
    private IPResult analysisIp(boolean isIpV4, String clientIp) {
        IPResult rec = null;
        try {
            if (isIpV4) {
                rec = locIpV4.IPQuery(clientIp);
            } else {
                rec = locIpV6.IPQuery(clientIp);
            }
        } catch (Exception e) {
            logger.error("analysisIp error ", e);
        }
        return rec;
    }

    /**
     * @param rawMessage 请求数据模型
     * @return 日志列表
     */
    @Override
    public List<LogBean> analysisData(RawMessage rawMessage) {
        List<LogBean> logBeanList = new ArrayList<>();
        Region region = analysisRegionFromIp(rawMessage.getClientIp());

        try {
            String data = rawMessage.getData();
            if (data == null) {
                data = rawMessage.getData_list();
            }

            JsonNode array = objectMapper.readTree(data);

            /* 获取全局项目配置 */
            ProjectSetting projectSetting = constsDataHolder.getHtProjectSetting().get("clklog-global");
            /* 依据项目编码获取相应的项目配置 */
            if (constsDataHolder.getHtProjectSetting().containsKey(rawMessage.getProject())) {
                projectSetting = constsDataHolder.getHtProjectSetting().get(rawMessage.getProject());
            }
            if (array.isArray()) {
                for (JsonNode jn : array) {
                    LogBean logBean = ExtractUtil.extractToLogBean(jn, userAgentAnalyzer, projectSetting, region, constsDataHolder.getHtForPhoneModelBrand(), rawMessage);
                    if (ExtractUtil.filterData(logBean, projectSetting)) {
                        logBeanList.add(logBean);
                    }
                }
            } else {
                LogBean logBean = ExtractUtil.extractToLogBean(array, userAgentAnalyzer, projectSetting, region, constsDataHolder.getHtForPhoneModelBrand(), rawMessage);
                if (ExtractUtil.filterData(logBean, projectSetting)) {
                    logBeanList.add(logBean);
                }
            }
        } catch (Exception ex) {
            logger.error("analysisData err", ex);
        }

        return logBeanList;
    }

    /**
     * @param rawMessageList 请求数据模型
     */
    @Override
    public void saveToClickHouse(List<RawMessage> rawMessageList) {
        List<LogBean> allList = new ArrayList<>();
        for (RawMessage rawMessage : rawMessageList) {
            List<LogBean> logBeanList = analysisData(rawMessage);
            if (!logBeanList.isEmpty()) {
                allList.addAll(logBeanList);
            }
        }
        if (!allList.isEmpty()) {
            doSaveToClickHouse(allList);
        }
    }

    /**
     * 入库Clickhouse.
     *
     * @param logBeanList 日志列表
     */
    private void doSaveToClickHouse(List<LogBean> logBeanList) {
        List<User> userList = new ArrayList<>();
        /* 根据匿名ID分组日志 */
        Map<String, List<LogBean>> logBeanGroup = logBeanList.stream().collect(Collectors.groupingBy(l -> l.getProjectName() + "|" + l.getAnonymousId()));
        for (Map.Entry<String, List<LogBean>> entry : logBeanGroup.entrySet()) {
            for (LogBean logBean : entry.getValue()) {
                if (logBean.getTypeContext().startsWith("track")) {
                    logBean.setUserProp(objectMapper.createObjectNode());
                } else if (logBean.getTypeContext().startsWith("profile_")) {
                    /* 计算用户属性 */
                    JsonNode userProp = objectMapper.createObjectNode();
                    ProfileType profileType = EnumUtils.getEnum(ProfileType.class, logBean.getTypeContext());
                    if (profileType != null) {
                        userProp = getValuesMapOfProperties(logBean, constsDataHolder.getHtUserProperty().get(logBean.getProjectName()));
                    }
                    logBean.setUserProp(userProp);
                }
            }
            /* 处理用户 */
            for (int i = 0; i < entry.getValue().size(); i++) {
                LogBean profileLogBean = entry.getValue().get(i);
                LogBean lastLogBean = null;
                if (i > 0) {
                    lastLogBean = entry.getValue().get(i - 1);
                }
                /* 相同anonymous_id、distinct_id和type的日志的user_id直接使用之前的user_id. */
                if (lastLogBean != null && profileLogBean.getTypeContext().startsWith("track") && profileLogBean.getTypeContext().equalsIgnoreCase(lastLogBean.getTypeContext())
                        && profileLogBean.getDistinctId().equalsIgnoreCase(lastLogBean.getDistinctId()) && profileLogBean.getAnonymousId().equalsIgnoreCase(lastLogBean.getAnonymousId())) {
                    profileLogBean.setUserId(lastLogBean.getUserId());
                    profileLogBean.setIsFirstDay(lastLogBean.getIsFirstDay());
                } else {
                    User profileUser = analyzeUser(profileLogBean);
                    if (profileUser != null && profileUser.isValid()) {
                        userList.add(profileUser);
                    }
                    if (profileUser != null && StringUtils.isNotBlank(profileUser.getUserId())) {
                        profileLogBean.setUserId(profileUser.getUserId());
                        profileLogBean.setIsFirstDay(profileUser.isFirstDay() ? "true" : "false");
                    } else {
                        profileLogBean.setUserId(generateUserId(profileLogBean.getDistinctId(), profileLogBean.getAnonymousId()));
                    }
                }
            }
        }

        List<LogBean> trackList = new ArrayList<>();
        List<LogBean> eventList = new ArrayList<>();
        for (LogBean logBean : logBeanList) {
            if (logBean.getTypeContext().startsWith("track")) {
                /* 日志类型为track开头的，都保存在事件日志表 */
                eventList.add(logBean);
                if (logBean.getTypeContext().equalsIgnoreCase("track")) {
                    /* 日志类型为track的，都保存在原始日志表 */
                    trackList.add(logBean);
                }
            }
        }
        if (serverSettings.isInsertAnalysisTableEnable()) {
            saveAnalysisLog(trackList);
        }
        saveEvent(eventList);
        /* 按flush_time升序排序 */
        userList = userList.stream().sorted(Comparator.comparing(User::getFlushTime)).collect(Collectors.toList());
        saveUser(userList);
    }


    /**
     * 计算用户属性.
     *
     * @param oldProp            原属性
     * @param newProp            新属性
     * @param logType            日志类型
     * @param originalProperties 原日志的properties节点的所有子节点
     * @return the string
     */
    private String handleUserProp(String oldProp, JsonNode newProp, String logType, List<String> originalProperties) {
        String prop = "{}";

        try {
            JsonNode oldNode = convertToJsonNode(oldProp);
            JsonNode newNode = newProp;
            JsonNode mergedNode = null;
            if (ProfileType.profile_set.getName().equalsIgnoreCase(logType)) {
                mergedNode = ExtractUtil.handleProfileSet(oldNode, newNode, originalProperties);
            } else if (ProfileType.profile_set_once.getName().equalsIgnoreCase(logType)) {
                mergedNode = ExtractUtil.handleProfileSetOnce(oldNode, newNode, originalProperties);
            } else if (ProfileType.profile_increment.getName().equalsIgnoreCase(logType)) {
                mergedNode = ExtractUtil.handleProfileIncrement(oldNode, newNode, originalProperties);
            } else if (ProfileType.profile_append.getName().equalsIgnoreCase(logType)) {
                mergedNode = ExtractUtil.handleProfileAppend(oldNode, newNode, originalProperties, objectMapper);
            } else if (ProfileType.profile_unset.getName().equalsIgnoreCase(logType)) {
                mergedNode = ExtractUtil.handleProfileUnset(oldNode, newNode, originalProperties);
            }
            if (mergedNode != null) {
                prop = objectMapper.writeValueAsString(mergedNode);
            }
        } catch (Exception ex) {
            logger.error("handleUserProp err {},{},{}", oldProp, newProp, logType, ex);
        }
        return prop;
    }

    /**
     * 从日志信息里提取属性的值.
     *
     * @param logBean       日志信息
     * @param eventProperty 属性
     * @return 属性值
     */
    private JsonNode extractValue(LogBean logBean, Property eventProperty) {
        JsonNode value = NullNode.getInstance();
        if (eventProperty.getDataType().equalsIgnoreCase(DataType.String.getName())) {
            /* 提取String类型属性的值 */
            JsonNode propJn = logBean.getMapProp().get(eventProperty.getName());

            if (propJn instanceof NullNode) {
            } else if (propJn instanceof TextNode) {
                value = propJn;
            } else {
                value = propJn;
            }
        } else if (eventProperty.getDataType().equalsIgnoreCase(DataType.Number.getName())) {
            /* 提取Number类型属性的值 */
            try {
                value = DecimalNode.valueOf(new BigDecimal(logBean.getMapProp().get(eventProperty.getName()).asText()));
            } catch (Exception ex) {
                logger.error("extract {} value err {}", eventProperty.getName(), ex.getMessage());
            }
        } else if (eventProperty.getDataType().equalsIgnoreCase(DataType.DateTime.getName())) {
            /* 提取DateTime类型属性的值 */
            String date = logBean.getMapProp().get(eventProperty.getName()).asText();
            String dateValue = ExtractUtil.extractDate(date, eventProperty.getSourceFmtList());
            if (StringUtils.isBlank(dateValue)) {
                value = NullNode.getInstance();
                logger.error("extract {} value to date err, source value {}", eventProperty.getName(), date);
            } else {
                value = TextNode.valueOf(dateValue);
            }
        } else if (eventProperty.getDataType().equalsIgnoreCase(DataType.List.getName())) {
            /* 提前List类型属性的值 */
            try {
                value = logBean.getMapProp().get(eventProperty.getName());
            } catch (Exception ex) {
                logger.error("extract {} value err {}", eventProperty.getName(), ex.getMessage());
            }
        } else if (eventProperty.getDataType().equalsIgnoreCase(DataType.Bool.getName())) {
            /* 提前Bool类型属性的值 */
            try {
                JsonNode propNode = logBean.getMapProp().get(eventProperty.getName());
                if (propNode != null) {
                    String text = propNode.asText("");
                    if (("true").equals(text) || ("false").equals(text)) {
                        value = propNode;
                    } else if ("1".equalsIgnoreCase(text)) {
                        value = BooleanNode.valueOf(true);
                    } else if ("0".equalsIgnoreCase(text)) {
                        value = BooleanNode.valueOf(false);
                    }
                }
            } catch (Exception ex) {
                logger.error("extract {} value err {}", eventProperty.getName(), ex.getMessage());
            }
        }
        return value;
    }

    @Override
    public void loadCity() {
        try {
            /* 从redis读取城市中英文对照表，保存在本地缓存 */
            Map<Object, Object> entryMap = queueRedisTemplate.opsForHash().entries(redisConstsConfig.getCityEngChsMapKey());

            ConcurrentMap<String, String> htForCity = constsDataHolder.getHtForCity();
            for (Map.Entry<Object, Object> entry : entryMap.entrySet()) {
                htForCity.put(entry.getKey().toString(), entry.getValue().toString());
            }
        } catch (Exception ex) {
            logger.error("load City err", ex);
        }
    }

    @Override
    public void loadEventSetting() {
        /* 调用管理接口获取项目的事件属性信息,保存在本地缓存 */
        try {
            /* 读取本地缓存当前的事件列表 */
            Set<String> oldCommonPropKeys = new HashSet<>(constsDataHolder.getHtEventCommonProp().keySet());
            Set<String> oldExtendPropKeys = new HashSet<>(constsDataHolder.getHtEventExtendProp().keySet());

            HashMap<String, ProjectSetting> htProjectSetting = getProjectSetting();
            for (String projectName : htProjectSetting.keySet()) {

                // 读取redis中项目的事件公共属性
                Map<Object, Object> commonPropMap = queueRedisTemplate.opsForHash().entries(redisConstsConfig.getEventCommonPropMapKey() + "_" + projectName);
                HashMap<String, Property> commonPropList = new HashMap<>();
                for (Map.Entry<Object, Object> item : commonPropMap.entrySet()) {
                    Property property = new Property();
                    property.setName(item.getKey().toString());
                    property.setDataType(item.getValue().toString());
                    commonPropList.put(property.getName(), property);
                }
                constsDataHolder.getHtEventCommonProp().put(projectName, commonPropList);
                oldCommonPropKeys.remove(projectName);

                // 读取redis中项目的事件扩展属性
                // <event,<propertyName,property>>
                HashMap<String, HashMap<String, Property>> eventExtendPropMap = new HashMap<>();
                Map<Object, Object> eventMap = queueRedisTemplate.opsForHash().entries(redisConstsConfig.getEventMapKey() + "_" + projectName);
                for (Map.Entry<Object, Object> item : eventMap.entrySet()) {
                    eventExtendPropMap.put(item.getKey().toString(), new HashMap<>());
                }

                Map<Object, Object> extendPropMap = queueRedisTemplate.opsForHash().entries(redisConstsConfig.getEventExtendPropMapKey() + "_" + projectName);
                for (Map.Entry<Object, Object> item : extendPropMap.entrySet()) {
                    String[] keyPair = item.getKey().toString().split(",", -1);
                    String key = keyPair[0];
                    Property property = new Property();
                    property.setName(keyPair[1]);
                    property.setDataType(item.getValue().toString());
                    if (eventExtendPropMap.containsKey(key)) {
                        eventExtendPropMap.get(key).put(property.getName(), property);
                    } else {
                        HashMap<String, Property> propertyHashMap = new HashMap<String, Property>();
                        propertyHashMap.put(property.getName(), property);
                        eventExtendPropMap.put(key, propertyHashMap);
                    }
                }
                constsDataHolder.getHtEventExtendProp().put(projectName, eventExtendPropMap);
                oldExtendPropKeys.remove(projectName);

            }
            /* 从缓存中移除不存在的事件 */
            if (!oldCommonPropKeys.isEmpty()) {
                for (String key : oldCommonPropKeys) {
                    constsDataHolder.getHtEventCommonProp().remove(key);
                }
            }

            if (!oldExtendPropKeys.isEmpty()) {
                for (String key : oldExtendPropKeys) {
                    constsDataHolder.getHtEventExtendProp().remove(key);
                }
            }
        } catch (Exception ex) {
            logger.error("load EventSetting error", ex);
        }
    }

    @Override
    public void loadUserPropertySetting() {
        /* 调用管理接口获取项目的用户属性信息,保存在本地缓存 */
        try {
            /* 读取本地缓存当前的项目列表 */
            Set<String> oldKeys = new HashSet<>(constsDataHolder.getHtUserProperty().keySet());
            HashMap<String, ProjectSetting> htProjectSetting = getProjectSetting();
            for (String projectName : htProjectSetting.keySet()) {

                Map<Object, Object> map = queueRedisTemplate.opsForHash().entries(redisConstsConfig.getUserPropMapKey() + "_" + projectName);

                HashMap<String, Property> propertyHashMap = new HashMap<>();
                for (Map.Entry<Object, Object> item : map.entrySet()) {
                    Property property = new Property();
                    property.setName(item.getKey().toString());
                    property.setDataType(item.getValue().toString().split(",")[0]);
                    propertyHashMap.put(property.getName(), property);
                }
                constsDataHolder.getHtUserProperty().put(projectName, propertyHashMap);
                oldKeys.remove(projectName);
            }
            /* 从缓存中移除不存在的项目用户属性信息 */
            if (!oldKeys.isEmpty()) {
                for (String key : oldKeys) {
                    constsDataHolder.getHtUserProperty().remove(key);
                }
            }
        } catch (Exception ex) {
            logger.error("load UserPropertySetting error", ex);
        }
    }

    @Override
    public void loadProjectSetting() {
        try {
            HashMap<String, ProjectSetting> projectSettingHashMap = getProjectSetting();
            constsDataHolder.getHtProjectSetting().putAll(projectSettingHashMap);
        } catch (Exception ex) {
            logger.error("load ProjectSetting err", ex);
        }
    }

    /**
     * 获取项目配置.
     *
     * @return 项目配置
     */
    private HashMap<String, ProjectSetting> getProjectSetting() {
        HashMap<String, ProjectSetting> projectSettingHashMap = new HashMap<>();
        try {
            /* 从redis读取项目配置 */
            String projectSettingContent = queueRedisTemplate.opsForValue().get(redisConstsConfig.getProjectSettingKey());
            if (StringUtils.isNotBlank(projectSettingContent)) {
                projectSettingHashMap = objectMapper.readValue(projectSettingContent,
                        htProjectSettingTypeReference);

                for (Map.Entry<String, ProjectSetting> item : projectSettingHashMap.entrySet()) {
                    item.getValue().setPathRuleList(ExtractUtil.extractPathRule(item.getValue().getUriPathRules()));
                    if (item.getValue().getDataValidTimeScope() == null || item.getValue().getDataValidTimeScope().isEmpty()) {
                        item.getValue().setDataValidTimeScope(serverSettings.getDataValidTimeScope());
                    }
                    if (item.getValue().getSdkLibList() == null || item.getValue().getSdkLibList().isEmpty()) {
                        item.getValue().setSdkLibList(serverSettings.getSdkLibs());
                    }
                }
            }
        } catch (Exception ex) {
            logger.error("get ProjectSetting err", ex);
        }
        return projectSettingHashMap;
    }


    @Override
    public void loadPhoneModelBrand() {
        try {
            /* 从redis读取手机型号品牌映射表 */
            Map<Object, Object> entryMap = queueRedisTemplate.opsForHash().entries(redisConstsConfig.getPhoneModelBrandMapKey());

            ConcurrentMap<String, String> htForPhoneModelBrand = constsDataHolder.getHtForPhoneModelBrand();
            for (Map.Entry<Object, Object> entry : entryMap.entrySet()) {
                htForPhoneModelBrand.put(entry.getKey().toString(), entry.getValue().toString());
            }
        } catch (Exception ex) {
            logger.error("load PhoneModelBrand err", ex);
        }
    }


    @Override
    public void processRawMessage(List<String> strRawMessageList) {
        List<RawMessage> rawMessageList = new ArrayList<>();
        for (String strRawMessage : strRawMessageList) {
            if (strRawMessage.startsWith("{")) {
                RawMessage rawMessage = null;
                try {
                    rawMessage = objectMapper.readValue(strRawMessage, rawMessageTypeReference);
                } catch (JsonProcessingException e) {

                }
                if (rawMessage != null) {
                    rawMessageList.add(rawMessage);
                }
            } else {
                RawMessage rawMessage = extractRawMessageFromOldKafkaMessage(strRawMessage);
                if (rawMessage != null) {
                    rawMessageList.add(rawMessage);
                }
            }
        }

        saveToClickHouse(rawMessageList);
    }

    private RawMessage extractRawMessageFromOldKafkaMessage(String strRawMessage) {
        RawMessage rawMessage = null;
        try {
            String[] pair = strRawMessage.split(",");
            if (pair.length >= 6) {
                rawMessage = new RawMessage();
                rawMessage.setUa("");
                rawMessage.setReceiveTime(yMdHmsFORMAT.get().format(new Timestamp(Long.parseLong(pair[0]))));
                rawMessage.setProject(pair[1]);
                rawMessage.setToken(pair[2]);
                rawMessage.setCrc(pair[3]);
                rawMessage.setGzip(pair[4]);
                rawMessage.setClientIp(pair[5]);
                String content = strRawMessage.substring(pair[0].length() + pair[1].length() + pair[2].length()
                        + pair[3].length() + pair[4].length() + pair[5].length() + 6);
                if (content.startsWith("{")) {
                    rawMessage.setData(content);
                } else {
                    rawMessage.setData_list(content);
                }
            }

        } catch (Exception ex) {
            rawMessage = null;
        }
        return rawMessage;
    }

    /**
     * 获取第三方资源路径.
     *
     * @return the resource path
     */
    private String getResourcePath() {
        if (StringUtils.isBlank(serverSettings.getResourcePath())) {
            return System.getProperty("user.dir");
        } else {
            return serverSettings.getResourcePath();
        }
    }


    /**
     * 分析用户.
     *
     * @param latestLogBean 日志信息
     * @return 用户信息 user
     */
    private User analyzeUser(LogBean latestLogBean) {
        User user = null;

        String projectName = latestLogBean.getProjectName();
        String loginId = latestLogBean.getDistinctId();
        String anonymousId = latestLogBean.getAnonymousId();
        JsonNode prop = latestLogBean.getUserProp();
        String logType = latestLogBean.getTypeContext();
        SaveActionType actionType = prop.isEmpty() ? SaveActionType.None : SaveActionType.Insert;
        if ("$SignUp".equalsIgnoreCase(latestLogBean.getEvent())) {
            actionType = SaveActionType.Insert;
        }

        /* 存储anonymous_id相关的用户信息的key */
        String loginIdRelatedToAnonymousKey = "A_" + projectName + "_" + anonymousId;
        /* 存储login_id相关的用户信息的key */
        String loginIdRelatedToLoginKey = "L_" + projectName + "_" + loginId;

        List<String> loginIdList = queueRedisTemplate.opsForValue().multiGet(Arrays.asList(loginIdRelatedToAnonymousKey, loginIdRelatedToLoginKey));
        User anonymousUser = null;
        User loginUser = null;
        String userRelatedToAnonymous = loginIdList.get(0);
        String userRelatedToLogin = loginIdList.get(1);

        if (userRelatedToLogin == null) {
            loginUser = getProjectLoginUser(projectName, loginId);
        } else {
            try {
                loginUser = objectMapper.readValue(userRelatedToLogin, User.class);
            } catch (JsonProcessingException e) {

            }
        }

        if (loginUser == null) {
            if (userRelatedToAnonymous == null) {
                anonymousUser = getProjectAnonymousUser(projectName, loginId);
            } else {
                try {
                    anonymousUser = objectMapper.readValue(userRelatedToAnonymous, User.class);
                } catch (JsonProcessingException e) {

                }
            }

            if (anonymousUser == null) {
                /* 没有anonymous_id和login_id相关用户,说明是新用户*/
                user = createNewUser(latestLogBean, projectName, logType, actionType, loginIdRelatedToAnonymousKey, loginIdRelatedToLoginKey);
            } else {
                /* anonymousUser.getLoginId()为空，说明没绑定过login_id, */
                boolean needBindUser = StringUtils.isBlank(anonymousUser.getLoginId());
                if (!needBindUser) {
                    /* anonymousUser.getLoginId()非空且与login_id相同，说明已绑定过login_id, */
                    needBindUser = anonymousUser.getLoginId().equalsIgnoreCase(anonymousUser.getAnonymousId());
                }
                if (needBindUser) {
                    user = bindUser(latestLogBean, projectName, logType, actionType, loginIdRelatedToAnonymousKey, loginIdRelatedToLoginKey, anonymousUser);
                } else {
                    user = createNewUser(latestLogBean, projectName, logType, actionType, loginIdRelatedToAnonymousKey, loginIdRelatedToLoginKey);
                }
            }
        } else {
            /* 已有login_id相关用户 */
            user = bindUser(latestLogBean, projectName, logType, actionType, loginIdRelatedToAnonymousKey, loginIdRelatedToLoginKey, loginUser);
        }
        return user;
    }

    /**
     * Bind user user.
     *
     * @param latestLogBean                最新用户上报数据
     * @param projectName                  项目编码
     * @param logType                      用户日志类型
     * @param actionType                   用户信息更新类型
     * @param loginIdRelatedToAnonymousKey 保存与匿名Id关联的loginId的key
     * @param loginIdRelatedToLoginKey     保存与登录Id关联的loginId的key
     * @param oldUser                      原用户信息
     * @return the user
     */
    private User bindUser(LogBean latestLogBean, String projectName, String logType, SaveActionType actionType, String loginIdRelatedToAnonymousKey, String loginIdRelatedToLoginKey, User oldUser) {
        User user = new User();
        user.setProjectName(projectName);
        user.setLoginId(latestLogBean.getDistinctId());
        user.setAnonymousId(latestLogBean.getAnonymousId());
        user.setFlushTime(latestLogBean.getFlushTime());
        user.setLogType(logType);
        user.setProp(handleUserProp(oldUser.getUserProp(), latestLogBean.getUserProp(), user.getLogType(), latestLogBean.getOriginalProperties()));
        user.setUserProp(user.getProp());
        user.setCreateTime(oldUser.getCreateTime());
        user.setUserId(oldUser.getUserId());
        user.setFirstDay(oldUser.isFirstDay());
        if (yMdFORMAT.get().format(user.getCreateTime()).compareTo(yMdFORMAT.get().format(System.currentTimeMillis())) < 0) {
            user.setFirstDay(false);
        }

        if (actionType.equals(SaveActionType.None)) {
            user.setUpdateAction(SaveActionType.None.getName());
        } else if (oldUser.getFlushTime() <= user.getFlushTime()) {
            /* 原用户数据上报时间不大于当前的上报时间，根据原UpdateAction确定当前用户的UpdateAction */
            if (oldUser.getUpdateAction() == SaveActionType.None.getName()) {
                user.setUpdateAction(SaveActionType.Insert.getName());
            } else {
                user.setUpdateAction(SaveActionType.Update.getName());
            }
            saveSysUserToRedis(user, loginIdRelatedToAnonymousKey, loginIdRelatedToLoginKey);
        } else {
            user.setUpdateAction(SaveActionType.None.getName());
        }

        if (!actionType.equals(SaveActionType.None)) {
            user.setValid(true);
        }
        return user;
    }

    /**
     * 创建用户.
     *
     * @param latestLogBean                最新用户上报数据
     * @param projectName                  项目编码
     * @param logType                      用户日志类型
     * @param actionType                   用户信息更新类型
     * @param loginIdRelatedToAnonymousKey 保存与匿名Id关联的loginId的key
     * @param loginIdRelatedToLoginKey     保存与登录Id关联的loginId的key
     * @return the user
     */
    private User createNewUser(LogBean latestLogBean, String projectName, String logType, SaveActionType actionType, String loginIdRelatedToAnonymousKey, String loginIdRelatedToLoginKey) {
        User user = new User();
        user.setProjectName(projectName);
        user.setLoginId(latestLogBean.getDistinctId());
        user.setAnonymousId(latestLogBean.getAnonymousId());
        user.setFlushTime(latestLogBean.getFlushTime());
        user.setLogType(logType);
        user.setProp(handleUserProp("{}", latestLogBean.getUserProp(), user.getLogType(), latestLogBean.getOriginalProperties()));
        user.setUserProp(user.getProp());
        user.setCreateTime(Timestamp.valueOf(latestLogBean.getCreateTime()));
        user.setUserId(generateUserId(user.getLoginId(), user.getAnonymousId()));
        boolean isFirstDay = true;
        isFirstDay |= StringUtils.isBlank(latestLogBean.getIsFirstDay());
        user.setFirstDay(isFirstDay);
        user.setUpdateAction(actionType.getName());
        user.setValid(true);
        saveSysUserToRedis(user, loginIdRelatedToAnonymousKey, loginIdRelatedToLoginKey);
        return user;
    }

    /**
     * 保存用户信息到redis.
     *
     * @param sysUser                      系统用户信息
     * @param loginIdRelatedToAnonymousKey 存储anonymous_id相关的用户信息的key
     * @param loginIdRelatedToLoginKey     存储login_id相关的用户信息的key
     */
    private void saveSysUserToRedis(User sysUser, String loginIdRelatedToAnonymousKey, String loginIdRelatedToLoginKey) {

        String userInfo = "";
        try {
            userInfo = objectMapper.writeValueAsString(sysUser);
        } catch (JsonProcessingException e) {
            logger.error("json processing error", e);
        }

        RedisSerializer<String> queueRs = (RedisSerializer<String>) queueRedisTemplate.getKeySerializer();
        byte[] btUserInfo = queueRs.serialize(userInfo);
        queueRedisTemplate.executePipelined(new RedisCallback<Object>() {
            @Override
            public Object doInRedis(RedisConnection connection) throws DataAccessException {
                // 第3天凌晨过期
                Expiration expireSeconds = Expiration.seconds((259200 - (int) ((System.currentTimeMillis() % 86400000L + TimeZone.getDefault().getRawOffset()) / 1000)) + new Random().nextInt(21600));
                connection.set(queueRs.serialize(loginIdRelatedToAnonymousKey), btUserInfo, expireSeconds, RedisStringCommands.SetOption.UPSERT);
                connection.set(queueRs.serialize(loginIdRelatedToLoginKey), btUserInfo, expireSeconds, RedisStringCommands.SetOption.UPSERT);
                return null;
            }
        });
    }

    /**
     * 获取匿名用户信息.
     *
     * @param projectName 项目编码
     * @param anonymousId 匿名ID
     * @return the anonymous user
     */
    private User getProjectAnonymousUser(String projectName, String anonymousId) {
        User user = null;
        String sql = "select user_id,project_name,login_id,anonymous_id,is_first_day,user_prop,create_time,update_time,flush_time from `log_user_ano_" + projectName + "` where anonymous_id=? order by flush_time desc limit 1";
        List<User> userList = clickHouseJdbcTemplate.query(sql, new Object[]{anonymousId},
                new BeanPropertyRowMapper<User>(User.class));
        if (!userList.isEmpty()) {
            user = userList.get(0);
        }
        return user;
    }

    /**
     * 获取登录用户信息.
     *
     * @param projectName 项目编码
     * @param anonymousId 匿名ID
     * @return the login user
     */
    private User getProjectLoginUser(String projectName, String anonymousId) {
        User user = null;
        String sql = "select user_id,project_name,login_id,anonymous_id,is_first_day,user_prop,create_time,update_time,flush_time from `log_user_login_" + projectName + "` where login_id=? order by flush_time desc limit 1";
        List<User> userList = clickHouseJdbcTemplate.query(sql, new Object[]{anonymousId},
                new BeanPropertyRowMapper<User>(User.class));
        if (!userList.isEmpty()) {
            user = userList.get(0);
        }
        return user;
    }

    /**
     * 生成系统用户Id.
     *
     * @param loginId     登录ID
     * @param anonymousId 匿名ID
     * @return the string
     */
    private String generateUserId(String loginId, String anonymousId) {
        if (StringUtils.isEmpty(loginId) || loginId.equalsIgnoreCase(anonymousId)) {
            return anonymousId;
        } else {
            return loginId + "_" + anonymousId;
        }
    }

    /**
     * 批量入库clickhouse的log_analysis原始日志表
     *
     * @param trackList track日志列表
     */
    private void saveAnalysisLog(List<LogBean> trackList) {
        if (!trackList.isEmpty()) {
            String sql = "insert into log_analysis (distinct_id,event,flush_time,lib,url,url_path,title,latest_referrer," +
                    "latest_search_keyword,is_first_day,log_time,stat_date,stat_hour,project_name,client_ip,country,province,city,app_version,brand,browser,latest_referrer_host," +
                    "manufacturer,model,os,os_version,event_duration,event_session_id,raw_url,create_time,internal_search_keyword,log_id,user_id,app_crashed_reason,is_first_day_frontend)" +
                    " values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            try {
                clickHouseJdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                    @Override
                    public void setValues(PreparedStatement pst, int i) throws SQLException {
                        LogBean value = trackList.get(i);
                        pst.setString(1, value.getDistinctId());
                        pst.setString(2, value.getEvent());
                        pst.setString(3, String.valueOf(value.getFlushTime()));
                        pst.setString(4, value.getLib());
                        pst.setString(5, value.getUrl());
                        pst.setString(6, value.getUrlPath());
                        pst.setString(7, value.getTitle());
                        pst.setString(8, value.getLatestReferrer());
                        pst.setString(9, value.getLatestSearchKeyword());
                        pst.setString(10, value.getIsFirstDay());
                        pst.setTimestamp(11, value.getLogTime());
                        pst.setString(12, value.getStatDate());
                        pst.setString(13, value.getStatHour());
                        pst.setString(14, value.getProjectName());
                        pst.setString(15, value.getClientIp());
                        pst.setString(16, value.getCountry());
                        pst.setString(17, value.getProvince());
                        pst.setString(18, value.getCity());
                        pst.setString(19, value.getAppVersion());
                        pst.setString(20, value.getBrand());
                        pst.setString(21, value.getBrowser());
                        pst.setString(22, value.getLatestReferrerHost());
                        pst.setString(23, value.getManufacturer());
                        pst.setString(24, value.getModel());
                        pst.setString(25, value.getOs());
                        pst.setString(26, value.getOsVersion());
                        pst.setDouble(27, value.getEventDuration());
                        pst.setString(28, value.getEventSessionId());
                        pst.setString(29, value.getRawUrl());
                        pst.setString(30, value.getCreateTime());
                        pst.setString(31, value.getInternalSearchKeyword());
                        pst.setString(32, value.getLogId());
                        pst.setString(33, value.getUserId());
                        pst.setString(34, value.getAppCrashedReason());
                        pst.setString(35, value.getIsFirstDayOfFrontend());
                    }

                    @Override
                    public int getBatchSize() {
                        return trackList.size();
                    }
                });
            } catch (Exception e) {
                logger.error("saveAnalysisLog error:" + e.getMessage());
            }
        }
    }

    /**
     * 批量入库clickhouse的log_event事件日志表.
     *
     * @param eventList 事件日志表
     */
    private void saveEvent(List<LogBean> eventList) {
        Map<String, List<LogBean>> logGroupByProjectName = eventList.stream().collect(Collectors.groupingBy(LogBean::getProjectName));

        for (Map.Entry<String, List<LogBean>> logOfProjectName : logGroupByProjectName.entrySet()) {
            saveProjectEventLog(logOfProjectName.getValue(), logOfProjectName.getKey());
        }
    }

    private void saveProjectEventLog(List<LogBean> eventList, String projectName) {
        HashMap<String, HashMap<String, Property>> eventPropMap = new HashMap<>();

        // 本次处理时,获取所有的event
        List<String> eventNameList = eventList.stream().map(m -> m.getEvent()).distinct().collect(Collectors.toList());

        HashMap<String, Property> commonProp = new HashMap<>();
        if (constsDataHolder.getHtEventCommonProp().containsKey(projectName)) {
            commonProp = constsDataHolder.getHtEventCommonProp().get(projectName);
        }

        //对每个event,获取公共属性和其扩展属性，放入eventPropMap
        for (String eventName : eventNameList) {
            HashMap<String, Property> propertyHashMap = new HashMap<>();
            if (constsDataHolder.getHtEventExtendProp().containsKey(projectName)
                    && constsDataHolder.getHtEventExtendProp().get(projectName).containsKey(eventName)) {

                propertyHashMap.putAll(commonProp);
                HashMap<String, Property> extendProp = constsDataHolder.getHtEventExtendProp().get(projectName).get(eventName);
                propertyHashMap.putAll(extendProp);
            }
            eventPropMap.put(eventName, propertyHashMap);
        }
        List<EventLog> eventLogList = new ArrayList<>();

        TreeMap<String, String> fieldMap = new TreeMap<>();
        for (LogBean logBean : eventList) {
            HashMap<String, Property> propertyMap = eventPropMap.get(logBean.getEvent());

            JsonNode propValueMap = getValuesMapOfProperties(logBean, propertyMap);

            propValueMap.fields().forEachRemaining(json -> {
                fieldMap.put(json.getKey(), json.getKey());
            });

            EventLog eventLog = new EventLog();
            eventLog.setLogId(logBean.getLogId());
            eventLog.setProjectName(logBean.getProjectName());
            eventLog.setClientIp(logBean.getClientIp());
            eventLog.setUserId(logBean.getUserId());
            eventLog.setLogTime(logBean.getLogTime());
            eventLog.setStatDate(logBean.getStatDate());
            eventLog.setStatHour(logBean.getStatHour());
            eventLog.setStatMonth(TimeUtils.getFirstDayOfMonth(logBean.getStatDate()));
            long week = TimeUtils.getCurrentWeekTimeFrame(logBean.getLogTime())[0];
            eventLog.setStatWeek(this.yMdFORMAT.get().format(new Timestamp(week)));
            eventLog.setEventName(logBean.getEvent());
            eventLog.setEventSessionId(logBean.getEventSessionId());
            eventLog.setPropValueMap(propValueMap);
            eventLog.setFlushTime(logBean.getFlushTime());
            eventLogList.add(eventLog);

        }
        if (!eventLogList.isEmpty()) {
            List<String> regularField = new ArrayList<>(Arrays.asList("log_id", "project_name", "client_ip", "user_id", "log_time", "stat_date", "event_name", "event_session_id", "stat_hour", "stat_week", "stat_month", "flush_time", "create_time"));

            String sql = "insert into `log_event_" + projectName + "` (" + String.join(",", regularField);
            String placeSql = "?,?,?,?,?,?,?,?,?,?,?,?,?";
            for (String field : fieldMap.keySet()) {
                if (!regularField.contains(field)) {
                    sql += ",`" + field + "`";
                    placeSql += ",?";
                }
            }
            sql += ") values (" + placeSql + ")";

            try {
                Timestamp createTime = new Timestamp(System.currentTimeMillis());
                clickHouseJdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                    @Override
                    public void setValues(PreparedStatement pst, int i) throws SQLException {
                        EventLog value = eventLogList.get(i);
                        pst.setString(1, value.getLogId());
                        pst.setString(2, value.getProjectName());
                        pst.setString(3, value.getClientIp());
                        pst.setString(4, value.getUserId());
                        pst.setTimestamp(5, value.getLogTime());
                        pst.setString(6, value.getStatDate());
                        pst.setString(7, value.getEventName());
                        pst.setString(8, value.getEventSessionId());
                        pst.setString(9, value.getStatHour());
                        pst.setString(10, value.getStatWeek());
                        pst.setString(11, value.getStatMonth());
                        pst.setLong(12, value.getFlushTime());
                        pst.setTimestamp(13, createTime);
                        int colIndex = 14;
                        HashMap<String, Property> propertyMap = eventPropMap.get(value.getEventName());
                        for (String field : fieldMap.keySet()) {
                            if (!regularField.contains(field)) {
                                Object propValue = getPropValue(field, propertyMap, value.getPropValueMap());
                                pst.setObject(colIndex, propValue);
                                colIndex++;
                            }
                        }
                    }

                    @Override
                    public int getBatchSize() {
                        return eventLogList.size();
                    }
                });
            } catch (Exception e) {
                logger.error("saveEvent error:" + e.getMessage());
            }
        }
    }

    /**
     * 从日志里提取属性的值.
     *
     * @param logBean     日志信息
     * @param propertyMap 属性
     * @return 属性值
     */
    private JsonNode getValuesMapOfProperties(LogBean logBean, HashMap<String, Property> propertyMap) {
        ObjectNode mapProp = objectMapper.createObjectNode();

        if (propertyMap != null && !propertyMap.isEmpty()) {
            logBean.getMapProp().fields().forEachRemaining(json -> {
                if (propertyMap.containsKey(json.getKey())) {
                    Property property = propertyMap.get(json.getKey());
                    JsonNode obj = extractValue(logBean, property);
                    if (!(obj instanceof NullNode)) {
                        mapProp.put(property.getName(), obj);
                    }
                }
            });
        }
        return mapProp;
    }

    @Override
    public void saveUser(List<User> userList) {
        Map<String, List<User>> userGroupByProjectName = userList.stream().collect(Collectors.groupingBy(User::getProjectName));

        for (Map.Entry<String, List<User>> userOfProjectName : userGroupByProjectName.entrySet()) {
            saveUser(userOfProjectName.getValue(), userOfProjectName.getKey());
        }
    }

    public void saveUser(List<User> userList, String projectName) {
        List<User> userToInsertList = new ArrayList<>();
        for (User user : userList) {
            if (user.getUpdateAction() == SaveActionType.Update.getName() || user.getUpdateAction() == SaveActionType.Insert.getName()) {
                userToInsertList.add(user);
            }
        }
        /* 用户信息插入用户表 */
        if (!userToInsertList.isEmpty()) {
            saveUser(userToInsertList, projectName, "");

            saveUser(userToInsertList, projectName, "ano");

            saveUser(userToInsertList, projectName, "login");
        }
    }

    public void saveUser(List<User> userToInsertList, String projectName, String userType) {
        List<String> regularField = new ArrayList<>(Arrays.asList("user_id", "project_name", "login_id", "anonymous_id", "is_first_day", "user_prop", "create_time", "update_time", "flush_time"));

        String sql = "insert into `log_user_";
        String placeSql = "?,?,?,?,?,?,?,?,?";
        if (!userType.isEmpty()) {
            sql += userType + "_";
        }
        sql += projectName + "` (" + String.join(",", regularField);

        HashMap<String, Property> propertyMap = constsDataHolder.getHtUserProperty().get(projectName);

        for (String field : propertyMap.keySet()) {
            if (!regularField.contains(field)) {
                sql += ",`" + field + "`";
                placeSql += ",?";
            }
        }
        sql += ") values (" + placeSql + ")";

        try {
            Timestamp createTime = new Timestamp(System.currentTimeMillis());
            clickHouseJdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement pst, int i) throws SQLException {
                    User value = userToInsertList.get(i);
                    pst.setString(1, value.getUserId());
                    pst.setString(2, value.getProjectName());
                    pst.setString(3, value.getLoginId());
                    pst.setString(4, value.getAnonymousId());
                    pst.setBoolean(5, value.isFirstDay());
                    pst.setObject(6, value.getProp());
                    pst.setTimestamp(7, value.getCreateTime());
                    pst.setTimestamp(8, createTime);
                    pst.setLong(9, value.getFlushTime());
                    int colIndex = 10;
                    JsonNode propValueJn = null;
                    try {
                        propValueJn = objectMapper.readTree(value.getProp());
                    } catch (JsonProcessingException e) {

                    }
                    for (String field : propertyMap.keySet()) {
                        if (!regularField.contains(field)) {
                            Object propValue = getPropValue(field, propertyMap, propValueJn);
                            pst.setObject(colIndex, propValue);
                            colIndex++;
                        }
                    }
                }

                @Override
                public int getBatchSize() {
                    return userToInsertList.size();
                }
            });
        } catch (Exception e) {
            logger.error("saveUser error:" + e.getMessage());
        }
    }

    private Object getPropValue(String field, HashMap<String, Property> propertyHashMap, JsonNode jn) {
        Object propValue = null;
        String dataType = DataType.String.getName();
        if (propertyHashMap.get(field) != null) {
            dataType = propertyHashMap.get(field).getDataType();
        }
        if (dataType.equalsIgnoreCase(DataType.List.toString())) {
            propValue = ExtractUtil.convertMixedArrayNode(jn.get(field));

        } else {
            Object object = jn.get(field);
            if (object != null) {
                propValue = jn.get(field).asText();
            } else {
                propValue = jn.get(field);
            }
        }
        return propValue;
    }

    private JsonNode convertToJsonNode(String oldProp) {
        JsonNode oldNode = null;
        try {
            oldNode = objectMapper.readTree(oldProp);
        } catch (Exception ex) {
            String _oldProp = ExtractUtil.convertKvToJson(oldProp);
            try {
                oldNode = objectMapper.readTree(_oldProp);
            } catch (Exception ex2) {
                oldNode = null;
            }
        }
        if (oldNode == null) {
            oldNode = objectMapper.createObjectNode();
        }
        return oldNode;
    }
}
