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

import lombok.Data;

import java.sql.Timestamp;

/**
 * 用户信息.
 */
@Data
public class User {
    /**
     * 登录id.
     */
    private String loginId;

    /**
     * 匿名id.
     */
    private String anonymousId;

    /**
     * 用户id.
     */
    private String userId;

    /**
     * 上报时间.
     */
    private long flushTime;

    /**
     * 创建时间.
     */
    private Timestamp createTime;

    /**
     * 属性.
     */
    private String prop;

    /**
     * 项目编码.
     */
    private String projectName;

    /**
     * 更新类型.
     */
    private int updateAction;

    /**
     * 日志类型.
     */
    private String logType;

    /**
     * 是否有效.
     */
    private boolean isValid;

    /**
     * 原有属性.
     */
    private String userProp;

    /**
     * 新老用户(0:老,1:新).
     */
    private boolean isFirstDay;
}
