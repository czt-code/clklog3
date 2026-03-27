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

/**
 * 事件日志.
 */
@Data
public class EventLog {
    /**
     * 日志id.
     */
    private String logId;
    /**
     * 项目编码.
     */
    private String projectName;
    /**
     * 客户端IP.
     */
    private String clientIp;
    /**
     * 用户id.
     */
    private String userId;
    /**
     * 日志时间.
     */
    private Timestamp logTime;
    /**
     * 统计日期.
     */
    private String statDate;
    /**
     * 统计时刻.
     */
    private String statHour;
    /**
     * 统计周.
     */
    private String statWeek;
    /**
     * 统计月.
     */
    private String statMonth;
    /**
     * 事件名.
     */
    private String eventName;
    /**
     * 上报时间.
     */
    long flushTime = 0;
    /**
     * 会话id.
     */
    private String eventSessionId;
    /**
     * 事件属性.
     */
    private JsonNode propValueMap;
}
