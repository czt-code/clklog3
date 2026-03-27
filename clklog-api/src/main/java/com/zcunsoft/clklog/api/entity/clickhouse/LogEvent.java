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
import javax.persistence.Id;

import java.sql.Timestamp;

/**
 * 事件日志
 */
@Entity(name = "log_event")
@Data
public class LogEvent {

	@Id
	@Column
	private String logId;

    /**
     * 项目编码
     */
    @Column
    private String projectName;

    /**
     * 客户端IP.
     */
    @Column
    private String clientIp;

    /**
     * 用户ID.
     */
    @Column
    private String userId;

    /**
     * 触发时间.
     */
    @Column
    Timestamp logTime;

    /**
     * 采集日期.
     */
    @Column
    private String statDate;

    /**
     * 元事件名称.
     */
    @Column
    private String eventName;

    /**
     * 会话id.
     */
    @Column
    private String eventSessionId;

    /**
     * 事件属性.
     */
    @Column
    private String eventProp;

}
