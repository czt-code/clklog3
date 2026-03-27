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

package com.zcunsoft.clklog.api.entity.clickhouse;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import java.sql.Timestamp;

@Entity(name = "log_analysis")
@Data
public class LogAnalysisbydate {

    /**
     * 用户ID.
     */
	@Column
    String distinctId;
	
	@Column
    String eventSessionId;

    /**
     * 页面地址.
     */
	@Column
    String uri;
	
	@Column
	Timestamp logTime;

    /**
     * 页面标题.
     */
	@Column
	String title;

    /**
     * 客户端IP.
     */
	@Column
	String clientIp;
	
	@Column
	String kafkaDataTime;

    /**
     * 项目编码.
     */
	@Column
	String projectName;
    
    @Column
    String projectToken;
    
    @Column
    String crc;
    
    @Column
    String isCompress;
    
    @Column
    Timestamp statDate;
    @Column
    String statHour ;
    @Column
    String flushTime ;
    @Column
    String typeContext;
    
    @Column
    String event;
    
    @Column
    String time;
    
    @Column
    String trackId;
    
    @Column
    String identityCookieId;

    /**
     * 渠道.
     */
    @Column
    String lib;
    
    @Column
    String libMethod;
    
    @Column
    String libVersion;
    @Column
    String timezoneOffset;
    @Column
    String screenHeight;
    @Column
    String screenWidth;
    
    @Column
    String viewportHeight;
    @Column
    String viewportWidth;
    @Column
    String referrer;
    @Column
    String url;
    @Column
    String urlPath;
    @Column
    String latestReferrer;
    @Column
    String latestSearchKeyword;
    @Column
    String latestTrafficSourceType;

    /**
     * 是否首日访问.
     */
    @Column
    String isFirstDay;
    @Column
    String isFirstTime;
    @Column
    String referrerHost;
    @Column
    String elementId;
    @Column
    String placeId;
    @Column
    String adId;
    @Column
    String  planId;
    @Column
    Integer isAdClick;

    /**
     * 国家
     */
    @Column
    String country;

    /**
     * 省份
     */
    @Column
    String province;

    /**
     * 城市
     */
    @Column
    String city;
    @Column
    String appId;
    @Column
    String appName;
    @Column
    String appState;
    @Column
    String appVersion;
    @Column
    String brand;
    @Column
    String browser;
    @Column
    String browserVersion;
    @Column
    String carrier;
    @Column
    String deviceId;
    @Column
    String elementClassName;
    @Column
    String elementContent;
    @Column
    String elementName;
    @Column
    String elementPosition;
    @Column
    String elementSelector;
    @Column
    String elementTargetUrl;
    @Column
    String elementType;
    @Column
    String firstChannelAdId;
    @Column
    String firstChannelAdgroupId;
    @Column
    String firstChannelCampaignId;
    
    @Column
    String firstChannelClickId;
    @Column
    String firstChannelName;
    @Column
    String latestLandingPage;
    @Column
    String latestReferrerHost;
    @Column
    String latestScene;
    @Column
    String latestShareMethod;
    @Column
    String latestUtmCampaign;
    @Column
    String latestUtmContent;
    @Column
    String latestUtmMedium;
    @Column
    String latestUtmSource;
    @Column
    String latestUtmTerm;
    @Column
    Float latitude;
    @Column
    Float longitude;
    @Column
    String manufacturer;
    @Column
    String matchedKey;
    @Column
    String matchingKeyList;
    @Column
    String model;
    @Column
    String networkType;
    
    @Column
    String os;
    @Column
    String osVersion;
    @Column
    String receiveTime;
    @Column
    String screenName;
    @Column
    String screenOrientation;
    @Column
    String shortUrlKey;
    @Column
    String shortUrlTarget;
    @Column
    String sourcePackageName;
    @Column
    String trackSignupOriginalId;
    @Column
    String userAgent;
    @Column
    String utmCampaign;
    @Column
    String  utmContent;
    @Column
    String utmMatchingType;
    @Column
    String utmMedium;
    @Column
    String utmSource;
    @Column
    String utmTerm;
    @Column
    Integer viewportPosition;
    @Column
    String wifi;
    @Column
    Float eventDuration;
    @Column
    String downloadChannel;

    @Column
    String userKey;
    @Column
    Integer isLogined;
    
    @Column
    int uriCount;

    @Column
    String userId;
}
