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

package com.zcunsoft.clklog.processing.model;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 日志信息.
 */
@Data
public class LogBean {
    /**
     * The Kafka data time.
     */
    String kafkaDataTime = "";
    /**
     * 项目编码.
     */
    String projectName = "clklogapp";
    /**
     * 项目凭据.
     */
    String projectToken = "";
    /**
     * 客户端IP.
     */
    String clientIp = "";
    /**
     * 校验.
     */
    String crc = "";
    /**
     * 是否压缩.
     */
    String isCompress = "";
    /**
     * 用户 ID.
     */
    String distinctId = "";
    /**
     * 日志类型.
     */
    String typeContext = "";
    /**
     * 事件.
     */
    String event = "";
    /**
     * 日志时间戳.
     */
    long time = 0;
    /**
     * 日志采集id.
     */
    String trackId = "";
    /**
     * 上报时间.
     */
    long flushTime = 0;
    /**
     * 国家.
     */
    String country = "";
    /**
     * 省份.
     */
    String province = "";
    /**
     * 城市.
     */
    String city = "";
    /**
     * 用户身份 cookie id.
     */
    String identityCookieId = "";
    /**
     * sdk类型.
     */
    String lib = "";
    /**
     * 埋点方式.
     */
    String libMethod = "";
    /**
     * sdk版本.
     */
    String libVersion = "";
    /**
     * 时区偏移量.
     */
    String timezoneOffset = "";
    /**
     * 屏幕高度.
     */
    String screenHeight = "";
    /**
     * 屏幕宽度.
     */
    String screenWidth = "";
    /**
     * 视区高度.
     */
    String viewportHeight = "";
    /**
     * 视区宽度.
     */
    String viewportWidth = "";
    /**
     * 页面地址.
     */
    String url = "";
    /**
     * 页面路径.
     */
    String urlPath = "";
    /**
     * 前向地址.
     */
    String referrer = "";
    /**
     * 前向域名.
     */
    String referrerHost = "";
    /**
     * 页面标题.
     */
    String title = "";
    /**
     * 时长.
     */
    Double eventDuration = 0D;
    /**
     * 最近一次站外地址.
     */
    String latestReferrer = "";
    /**
     * 最近一次搜索引擎关键词.
     */
    String latestSearchKeyword = "";
    /**
     * 最近一次流量来源类型.
     */
    String latestTrafficSourceType = "";
    /**
     * 是否首日访问.
     */
    String isFirstDay = "";
    /**
     * 是否首次触发事件	.
     */
    String isFirstTime = "";
    /**
     * 日志时间.
     */
    Timestamp logTime = null;
    /**
     * 统计日期.
     */
    String statDate = "";
    /**
     * 统计时刻.
     */
    String statHour = "";
    /**
     * 元素 ID.
     */
    String elementId = "";
    /**
     * 应用唯一标识.
     */
    String appId = "";
    /**
     * 应用名称.
     */
    String appName = "";
    /**
     * App 状态.
     */
    String appState = "";
    /**
     * 应用版本.
     */
    String appVersion = "";
    /**
     * 崩溃原因.
     */
    String appCrashedReason = "";
    /**
     * 设备品牌.
     */
    String brand = "";
    /**
     * 浏览器.
     */
    String browser = "";
    /**
     * 浏览器版本.
     */
    String browserVersion = "";
    /**
     * 运营商.
     */
    String carrier = "";
    /**
     * 设备 ID.
     */
    String deviceId = "";
    /**
     * 元素样式名.
     */
    String elementClassName = "";
    /**
     * 元素内容.
     */
    String elementContent = "";
    /**
     * 元素名称.
     */
    String elementName = "";
    /**
     * 元素位置.
     */
    String elementPosition = "";
    /**
     * 元素选择器.
     */
    String elementSelector = "";
    /**
     * 元素链接地址.
     */
    String elementTargetUrl = "";
    /**
     * 元素类型.
     */
    String elementType = "";
    /**
     * 首次渠道广告创意 ID.
     */
    String firstChannelAdId = "";
    /**
     * 首次渠道广告组 ID.
     */
    String firstChannelAdgroupId = "";
    /**
     * 首次渠道广告计划 ID.
     */
    String firstChannelCampaignId = "";
    /**
     * 首次渠道监测点击 ID.
     */
    String firstChannelClickId = "";
    /**
     * 首次渠道名称.
     */
    String firstChannelName = "";
    /**
     * 最近一次落地页.
     */
    String latestLandingPage = "";
    /**
     * 最近一次站外域名.
     */
    String latestReferrerHost = "";
    /**
     * 最近一次启动场景.
     */
    String latestScene = "";
    /**
     * 最近一次分享时途径.
     */
    String latestShareMethod = "";
    /**
     * 最近一次广告系列名称.
     */
    String latestUtmCampaign = "";
    /**
     * 最近一次广告系列内容.
     */
    String latestUtmContent = "";
    /**
     * 最近一次广告系列媒介.
     */
    String latestUtmMedium = "";
    /**
     * 最近一次广告系列来源.
     */
    String latestUtmSource = "";
    /**
     * 最近一次广告系列字词.
     */
    String latestUtmTerm = "";
    /**
     * 纬度.
     */
    Double latitude;
    /**
     * 经度.
     */
    Double longitude;
    /**
     * 设备制造商.
     */
    String manufacturer = "";
    /**
     * 渠道匹配关键字.
     */
    String matchedKey = "";
    /**
     * 渠道匹配关键字列表.
     */
    String matchingKeyList = "";
    /**
     * 设备型号.
     */
    String model = "";
    /**
     * 网络类型.
     */
    String networkType = "";
    /**
     * 操作系统.
     */
    String os = "";
    /**
     * 操作系统版本	.
     */
    String osVersion = "";
    /**
     * 接收时间.
     */
    String receiveTime = "";
    /**
     * 页面名称.
     */
    String screenName = "";
    /**
     * 屏幕方向.
     */
    String screenOrientation = "";
    /**
     * 短链 Key.
     */
    String shortUrlKey = "";
    /**
     * 短链目标地址.
     */
    String shortUrlTarget = "";
    /**
     * 来源应用包名.
     */
    String sourcePackageName = "";
    /**
     * 关联原始 ID.
     */
    String trackSignupOriginalId = "";
    /**
     * UserAgent用户代理.
     */
    String userAgent = "";
    /**
     * 广告系列名称.
     */
    String utmCampaign = "";
    /**
     * 广告系列内容.
     */
    String utmContent = "";
    /**
     * 渠道追踪匹配模式.
     */
    String utmMatchingType = "";
    /**
     * 首次广告系列媒介.
     */
    String utmMedium = "";
    /**
     * 首次广告系列来源.
     */
    String utmSource = "";
    /**
     * 首次广告系列字词.
     */
    String utmTerm = "";
    /**
     * 视区距顶部的位置.
     */
    Integer viewportPosition;
    /**
     * 是否 WIFI 网络.
     */
    String wifi = "";
    /**
     * 用户key.
     */
    String userKey = "";
    /**
     * 是否登录 ID.
     */
    Integer isLogined = 0;
    /**
     * App下载渠道.
     */
    String downloadChannel = "";
    /**
     * 会话ID.
     */
    String eventSessionId = "";
    /**
     * 原页面地址.
     */
    String rawUrl = "";
    /**
     * 日志创建时间.
     */
    String createTime = "";
    /**
     * 站内关键词.
     */
    String internalSearchKeyword = "";
    /**
     * 匿名 ID.
     */
    String anonymousId;
    /**
     * 日志 ID.
     */
    String logId;
    /**
     * 用户 ID.
     */
    String userId = "";
    /**
     * 用户属性.
     */
    JsonNode userProp = null;
    /**
     * 属性Map.
     */
    JsonNode mapProp = null;
    /**
     * 日志原有属性名列表.
     */
    List<String> originalProperties = new ArrayList<>();

    /**
     * 记录前端的is_first_day.
     */
    String isFirstDayOfFrontend = "";
}
