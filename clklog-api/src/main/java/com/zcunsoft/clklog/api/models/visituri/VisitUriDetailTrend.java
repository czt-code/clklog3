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

package com.zcunsoft.clklog.api.models.visituri;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 受访页面详情趋势.
 */
@Schema(description = "受访页面详情趋势")
@Data
public class VisitUriDetailTrend {

    /**
     * 统计时间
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
     * 退出页次数
     */
    @Schema(description = "退出页次数")
    private Long exitCount = 0L;

    /**
     * 退出率
     */
    @Schema(description = "退出率")
    private float exitRate;

    /**
     * 入口页次数
     */
    @Schema(description = "入口页次数")
    private Long entryCount = 0L;

    /**
     * 平均访问时长
     */
    @Schema(description = "平均访问时长")
    private float avgVisitTime;

    /**
     * 贡献下游流量
     */
    @Schema(description = "贡献下游流量")
    private Long downPvCount = 0L;

    /**
     * 访问次数
     */
    @Schema(description = "访问次数")
    private Long visitCount = 0L;

}
