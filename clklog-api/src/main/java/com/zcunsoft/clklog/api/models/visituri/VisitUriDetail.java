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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "受访页面详情")
@Data
public class VisitUriDetail {
    @Schema(description = "页面")
    private String uri;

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

    @Schema(description = "贡献下游流量")
    private Long downPvCount = 0L;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "路径")
    private String uriPath;

    @Schema(description = "浏览量占比")
    private float pvRate;

    /**
     * 访问次数
     */
    @Schema(description = "访问次数")
    private Long visitCount = 0L;

    @Schema(description = "新访客数")
    private Long newUv = 0L;

    /**
     * 平均访问页数
     */
    @Schema(description = "平均访问页数")
    private float avgPv;

    /**
     * 页面浏览时长
     */
    @Schema(description = "页面浏览时长")
    private float visitTime;

    /**
     * 页面平均浏览时长
     */
    @Schema(description = "页面平均浏览时长")
    private float avgVisitTime;

    /**
     * 跳出率
     */
    @Schema(description = "跳出率")
    private float bounceRate;

    @Schema(description = "新访客比率")
    private float newUvRate;
}
