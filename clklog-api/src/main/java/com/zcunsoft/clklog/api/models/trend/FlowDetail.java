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

package com.zcunsoft.clklog.api.models.trend;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * 流量信息
 *
 */
@Schema(description = "流量信息")
@Data
public class FlowDetail {

    /**
     * 统计日期
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "统计日期")
    private String statTime;

    /**
     * 浏览量(PV)
     */
    @Schema(description = "浏览量(PV)")
    private Long pv = 0L;

    /**
     * 访问次数
     */
    @Schema(description = "访问次数")
    private Long visitCount = 0L;

    @Schema(description = "新访客数")
    private Long newUv = 0L;

    /**
     * 访客数(UV)
     */
    @Schema(description = "访客数(UV)")
    private Long uv = 0L;

    /**
     * IP数
     */
    @Schema(description = "IP数")
    private Long ipCount = 0L;

    /**
     * 平均访问页数
     */
    @Schema(description = "平均访问页数")
    private float avgPv;

    /**
     * 访问时长
     */
    @Schema(description = "访问时长")
    private Long visitTime = 0L;

    /**
     * 平均访问时长
     */
    @Schema(description = "平均访问时长")
    private float avgVisitTime;

    /**
     * 跳出率
     */
    @Schema(description = "跳出率")
    private float bounceRate;

    /**
     * 渠道
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "渠道")
    private String channel;

    /**
     * 浏览量占比
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "浏览量占比")
    private Float pvRate = 0.0f;

    /**
     * 访问次数占比
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "访问次数占比")
    private Float visitCountRate = 0.0f;

    /**
     * 访问时长占比
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "访问时长占比")
    private Float visitTimeRate;

    /**
     * 新访客数占比
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "新访客数占比")
    private Float newUvRate = 0.0f;

    /**
     * 访客数占比
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "访客数占比")
    private Float uvRate;

    /**
     * IP数占比
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "IP数占比")
    private Float ipCountRate;

    /**
     * 设备
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "设备")
    private String device;

    /**
     * 来源网站
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "来源网站")
    private String sourcesite;

    /**
     * 访客类型
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "访客类型")
    private String visitorType;

    /**
     * 搜索词
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "搜索词")
    private String searchword;

    /**
     * 省份
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "省份")
    private String province;

    /**
     * 国家或地区
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "国家或地区")
    private String country;

    /**
     * 城市
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "城市")
    private String city;

    /**
     * 贡献下游流量
     */
    @Schema(description = "贡献下游流量")
    private Long downPvCount = 0L;

    /**
     * 贡献下游流量率
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "贡献下游流量率")
    private Float downPvRate;

    /**
     * 退出页次数
     */
    @Schema(description = "退出页次数")
    private Long exitCount = 0L;

    /**
     * 退出率
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "退出率")
    private Float exitRate;

    /**
     * 入口页次数
     */
    @Schema(description = "入口页次数")
    private Long entryCount = 0L;

    /**
     * 入口率
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "入口率")
    private Float entryRate;

    /**
     * 页面URL
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "页面URL")
    private String uri;

    /**
     * 访客ID
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "访客ID")
	private String distinctId;


    /**
     * 访客ID
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "用户ID")
    private String userId;

    /**
     * 上次访问时间
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "上次访问时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Timestamp latestTime;

    /**
     * 回流访客
     */
    @Schema(description = "回流访客")
    private Long revisit = 0L;


    /**
     * 沉默访客
     */
    @Schema(description = "沉默访客")
    private Long silent = 0L;

    /**
     * 流失访客
     */
    @Schema(description = "流失访客")
    private Long churn = 0L;

    /**
     * 标题
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "标题")
	private String title;

    /**
     * 路径
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "路径")
	private String uriPath;

    /**
     * 操作系统
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "操作系统")
    private String os;

    /**
     * 最近一次站外前向地址
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "最近一次站外前向地址")
    private String latestReferrer;

    /**
     * 用户数
     */
    @Schema(description = "用户数")
    private Long uvCount = 0L;
}
