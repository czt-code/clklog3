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

package com.zcunsoft.clklog.api.poi;

import java.util.List;

import com.zcunsoft.clklog.api.handlers.IDimensionType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 下载流量趋势分析的请求
 */
@Schema(description = "下载流量趋势分析的请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class DownloadFlowTrendRequest extends DownloadBaseRequest {

	/**
	 * 时间类型
	 */
	@Schema(description = "时间类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "hour/day/week/month")
	@IDimensionType
	private String timeType;

	/**
	 * 下载列
	 */
	@Schema(description = "下载列", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"statTime\",\"pv\",\"pvRate\",\"visitCount\",\"uv\",\"newUv\",\"newUvRate\",\"ipCount\",\"bounceRate\",\"avgVisitTime\",\"avgPv\"]")
	private List<String> cols;
}
