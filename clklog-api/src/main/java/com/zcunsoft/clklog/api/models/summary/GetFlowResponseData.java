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

package com.zcunsoft.clklog.api.models.summary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "获取流量概览的响应数据")
@Data
public class GetFlowResponseData    {

    /**
     * 当前周期的流量概览信息
     */
    @Schema(description = "当前周期的流量概览信息")
    private FlowSummary current;

    /**
     * 当日预测的流量概览信息
     */
    @Schema(description = "当日预测的流量概览信息")
    private FlowSummary currentPrediction;

    /**
     * 前一周期的流量概览信息
     */
    @Schema(description = "前一周期的流量概览信息")
    private FlowSummary previous;

    /**
     * 当前周期的同期流量概览信息
     */
    @Schema(description = "当前周期的同期流量概览信息")
    private FlowSummary samePeriod;
}
