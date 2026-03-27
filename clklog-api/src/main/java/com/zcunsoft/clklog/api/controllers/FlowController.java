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

package com.zcunsoft.clklog.api.controllers;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.zcunsoft.clklog.api.models.summary.GetFlowRequest;
import com.zcunsoft.clklog.api.models.summary.GetFlowResponse;
import com.zcunsoft.clklog.api.models.summary.GetFlowTrendRequest;
import com.zcunsoft.clklog.api.models.summary.GetFlowTrendResponse;
import com.zcunsoft.clklog.api.models.trend.GetFlowDetailResponse;
import com.zcunsoft.clklog.api.models.trend.GetFlowPreviousMinTotalRequest;
import com.zcunsoft.clklog.api.models.trend.GetFlowTotalResponse;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendDetailCompareRequest;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendDetailCompareResponse;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendDetailRequest;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendTotalRequest;
import com.zcunsoft.clklog.api.services.IReportService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 趋势分析
 */
@RestController
@RequestMapping(path = "flow")
@Tag(name = "趋势分析", description = "趋势分析")
public class FlowController {

	@Resource
	IReportService reportService;

	@Operation(summary = "获取流量概览及同环比数据")
	@RequestMapping(path = "/getFlow", method = RequestMethod.POST)
	public GetFlowResponse getFlow(@Valid @RequestBody GetFlowRequest getFlowRequest, HttpServletRequest request) {
		return reportService.getFlow(getFlowRequest);
	}

	@Operation(summary = "获取流量趋势统计数据")
	@RequestMapping(path = "/getFlowTrend", method = RequestMethod.POST)
	public GetFlowTrendResponse getFlowTrend(@Valid @RequestBody GetFlowTrendRequest getFlowTrendRequest,
			HttpServletRequest request) {
		return reportService.getFlowTrend(getFlowTrendRequest);
	}

	@Operation(summary = "获取流量合计数据")
	@RequestMapping(path = "/getFlowTotal", method = RequestMethod.POST)
	public GetFlowTotalResponse getFlowTotal(@Valid @RequestBody GetFlowTrendTotalRequest getFlowTrendTotalRequest,
			HttpServletRequest request) {
		return reportService.getFlowTotal(getFlowTrendTotalRequest);
	}

	@Operation(summary = "获取流量统计数据")
	@RequestMapping(path = "/getFlowDetail", method = RequestMethod.POST)
	public GetFlowDetailResponse getFlowDetail(@Valid @RequestBody GetFlowTrendDetailRequest getFlowTrendDetailRequest,
			HttpServletRequest request) {
		if (getFlowTrendDetailRequest.getPreviousHour() != null && getFlowTrendDetailRequest.getPreviousHour() > 0) {
			return reportService.getFlowDetailByPreviousHour(getFlowTrendDetailRequest);
		}
		return reportService.getFlowDetail(getFlowTrendDetailRequest);
	}

	@Operation(summary = "获取流量趋势统计对比数据")
	@RequestMapping(path = "/getFlowDetailByCompare", method = RequestMethod.POST)
	public GetFlowTrendDetailCompareResponse getFlowDetailByCompare(
			@Valid @RequestBody GetFlowTrendDetailCompareRequest getFlowTrendDetailCompareRequest,
			HttpServletRequest request) {
		return reportService.getFlowDetailByCompare(getFlowTrendDetailCompareRequest);
	}

	@Operation(summary = "获取流量近n分钟合计数据")
	@RequestMapping(path = "/getFlowPreviousMinTotal", method = RequestMethod.POST)
	public GetFlowTotalResponse getFlowPreviousMinTotal(
			@Valid @RequestBody GetFlowPreviousMinTotalRequest getFlowPreviousMinTotalRequest,
			HttpServletRequest request) {
		return reportService.getFlowPreviousMinTotal(getFlowPreviousMinTotalRequest);
	}
}
