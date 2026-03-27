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

package com.zcunsoft.clklog.api.models.visitor;

import lombok.Data;


import io.swagger.v3.oas.annotations.media.Schema;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 日志数据.
 */
@Schema(description = "日志数据")
@Data
public class LogAnalysis {


    /**
     * 用户ID.
     */
    @Schema(description = "用户ID")
    String distinctId;

    /**
     * 会话ID.
     */
    @Schema(description = "会话ID")
    String eventSessionId;

    /**
     * 页面地址.
     */
    @Schema(description = "页面地址")
    String uri;

    /**
     * 日志时间.
     */
    @Schema(description = "日志时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	Timestamp logTime;

    /**
     * 页面标题.
     */
    @Schema(description = "页面标题")
	String title;

    /**
     * 客户端IP.
     */
    @Schema(description = "客户端IP")
	String clientIp;

    /**
     * 项目编码.
     */
    @Schema(description = "项目编码")
	String projectName;


    /**
     * 页面路径.
     */
    @Schema(description = "页面路径")
    String uriPath;
    /**
     * 最近一次站外前向地址.
     */
    @Schema(description = "最近一次站外前向地址")
    String latestReferrer;

    /**
     * 前向域名.
     */
    @Schema(description = "前向域名")
    String referrerHost;

    /**
     * 国家
     */
    @Schema(description = "国家或地区")
    String country;

    /**
     * 省份
     */
    @Schema(description = "省份")
    String province;

    /**
     * 浏览器.
     */
    @Schema(description = "浏览器")
    String browser;

    /**
     * 设备制造商.
     */
    @Schema(description = "设备制造商")
    String manufacturer;


    /**
     * 操作系统.
     */
    @Schema(description = "操作系统")
    String os;


}
