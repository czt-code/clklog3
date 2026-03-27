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

package com.zcunsoft.clklog.api.cfg;

import org.springframework.boot.context.properties.ConfigurationProperties;


/**
 * redis常量配置类.
 */
@ConfigurationProperties("clklog.redisconsts")
public class RedisConstsConfig {

    /**
     * 项目的配置 key.
     */
    private String projectSettingKey = "ProjectSettingKey";

    /**
     * 项目的渠道的最新缓存时间戳.
     */
    private String latestTimeOfCacheChannelKey = "LatestTimeOfCacheChannel";


    /**
     * 项目的渠道 hash key.
     */
    private String projectChannelHashKey = "ProjectChannelHashKey";


    /**
     * 用户属性 hash key.
     */
    private String userPropMapKey = "UserPropMapKey";

    /**
     * 事件公共属性 hash key.
     */
    private String eventCommonPropMapKey = "EventCommonPropMapKey";

    /**
     * 事件扩展属性 hash key.
     */
    private String eventExtendPropMapKey = "EventExtendPropMapKey";

    public String getProjectSettingKey() {
        return projectSettingKey;
    }

    public void setProjectSettingKey(String projectSettingKey) {
        this.projectSettingKey = projectSettingKey;
    }

    public String getLatestTimeOfCacheChannelKey() {
        return latestTimeOfCacheChannelKey;
    }

    public void setLatestTimeOfCacheChannelKey(String latestTimeOfCacheChannelKey) {
        this.latestTimeOfCacheChannelKey = latestTimeOfCacheChannelKey;
    }

    public String getProjectChannelHashKey() {
        return projectChannelHashKey;
    }

    public void setProjectChannelHashKey(String projectChannelHashKey) {
        this.projectChannelHashKey = projectChannelHashKey;
    }

    public String getUserPropMapKey() {
        return userPropMapKey;
    }

    public void setUserPropMapKey(String userPropMapKey) {
        this.userPropMapKey = userPropMapKey;
    }

    public String getEventCommonPropMapKey() {
        return eventCommonPropMapKey;
    }

    public void setEventCommonPropMapKey(String eventCommonPropMapKey) {
        this.eventCommonPropMapKey = eventCommonPropMapKey;
    }

    public String getEventExtendPropMapKey() {
        return eventExtendPropMapKey;
    }

    public void setEventExtendPropMapKey(String eventExtendPropMapKey) {
        this.eventExtendPropMapKey = eventExtendPropMapKey;
    }
}
