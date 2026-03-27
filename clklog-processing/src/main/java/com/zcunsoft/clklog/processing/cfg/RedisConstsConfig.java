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

package com.zcunsoft.clklog.processing.cfg;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


/**
 * redis常量配置类.
 */
@ConfigurationProperties("clklog.redisconsts")
@Data
public class RedisConstsConfig {

    /**
     * Ip信息Hashkey.
     */
    private String clientIpRegionHashKey = "ClientIpRegionHash";

    /**
     * 登录ID关联的用户信息 Hashkey.
     */
    private String loginIdRelHashKey = "LoginIdRelHash";

    /**
     * 项目的统计 Hashkey.
     */
    private String projectStatHashKey = "ProjectStatHash";

    /**
     * 项目的日志数 Hashkey.
     */
    private String projectLogRecordCountHashKey = "ProjectLogRecordCountHash";

    /**
     * 项目的日志空间大小 Hashkey.
     */
    private String projectLogSpaceSizeHashKey = "ProjectLogSpaceSizeHash";

    /**
     * 项目的最新日志时间 Hashkey.
     */
    private String projectLogLatestTimeHashKey = "ProjectLogLatestTimeHash";

    /**
     * 项目的数据库表记录数 Hashkey.
     */
    private String projectDbRecordCountHashKey = "ProjectDbRecordCountHash";

    /**
     * 项目的数据库表空间大小 hash key.
     */
    private String projectDbSpaceSizeHashKey = "ProjectDbSpaceSizeHash";

    /**
     * 项目的配置 key.
     */
    private String projectSettingKey = "ProjectSettingKey";

    /**
     * 城市中英文对照表 hash key.
     */
    private String cityEngChsMapKey = "CityEngChsMapKey";

    /**
     * 手机型号品牌对照表 hash key.
     */
    private String phoneModelBrandMapKey = "PhoneModelBrandMapKey";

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

    /**
     * 事件 hash key.
     */
    private String eventMapKey = "EventMapKey";
}
