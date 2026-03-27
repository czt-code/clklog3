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

package com.zcunsoft.clklog.api.models.eventanalysis;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zcunsoft.clklog.api.sql.model.FunnelMeasurement;
import com.zcunsoft.clklog.sql.enums.DimensionType;
import com.zcunsoft.clklog.sql.models.ByField;
import com.zcunsoft.clklog.sql.models.Filter;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 漏斗分析
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class FunnelAnalysis extends Funnel {

	/**
	 * 维度
	 */
	@Schema(description = "维度")
	private List<ByField> byFields = new ArrayList<>();

	/**
	 * 指标
	 */
	@Schema(description = "指标", example = "PV/UV")
	@NotNull
	private FunnelMeasurement measurement = FunnelMeasurement.PV;

	/**
	 * 统计开始日期
	 */
	@Schema(description = "统计开始日期")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@NotNull
	private LocalDate startDate;

	/**
	 * 统计结束日期
	 */
	@Schema(description = "统计结束日期")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@NotNull
	private LocalDate endDate;

	/**
	 * 全局过滤条件
	 */
	@Schema(description = "全局筛选条件")
	private Filter filter;

	/**
	 * 日期维度
	 */
	@Schema(description = "日期维度")
	private DimensionType dataType;
	
}
