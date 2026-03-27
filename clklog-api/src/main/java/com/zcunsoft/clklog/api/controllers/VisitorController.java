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

import com.zcunsoft.clklog.api.models.summary.GetVisitorSummaryRequest;
import com.zcunsoft.clklog.api.models.summary.GetVisitorSummaryResponse;
import com.zcunsoft.clklog.api.models.visitor.*;
import com.zcunsoft.clklog.api.services.IReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 访客分析
 */
@RestController
@RequestMapping(path = "visitor")
@Tag(name = "访客分析", description = "访客分析")
public class VisitorController {
    @Resource
    IReportService reportService;


    @Operation(summary = "获取新老访客访问统计数据")
    @RequestMapping(path = "/getVisitor", method = RequestMethod.POST)
    public GetVisitorSummaryResponse getVisitor(@Valid @RequestBody GetVisitorSummaryRequest getVisitorRequest, HttpServletRequest request) {
         return reportService.getVisitor(getVisitorRequest);
    }

    @Operation(summary = "获取新老访客访问统计数据")
    @RequestMapping(path = "/getVisitorDetail", method = RequestMethod.POST)
    public GetVisitorDetailResponse getVisitorDetail(@Valid @RequestBody GetVisitorDetailRequest getVisitorDetailRequest, HttpServletRequest request) {
    	return reportService.getVisitorDetail(getVisitorDetailRequest);
    }

    @Operation(summary = "获取访客类型合计数据")
    @RequestMapping(path = "/getVisitorTotal", method = RequestMethod.POST)
    public GetVisitorTotalResponse getVisitorTotal(@Valid @RequestBody GetVisitorDetailRequest getVisitorDetailRequest, HttpServletRequest request) {
        return reportService.getVisitorTotal(getVisitorDetailRequest);
    }

    @Operation(summary = "获取访客按渠道统计数据")
    @RequestMapping(path = "/getVisitorChannel", method = RequestMethod.POST)
    public GetVisitorChannelResponse getVisitorChannel(@Valid @RequestBody GetVisitorChannelRequest getVisitorChannelRequest, HttpServletRequest request) {
        return reportService.getVisitorChannel(getVisitorChannelRequest);
    }

    @Operation(summary = "分页获取访客列表")
    @RequestMapping(path = "/getVisitorList", method = RequestMethod.POST)
    public GetVisitorListPageResponse getVisitorList(@Valid @RequestBody GetVisitorListPageRequest getVisitorListPageRequest, HttpServletRequest request) {
        return reportService.getVisitorList(getVisitorListPageRequest);
    }

    @Operation(summary = "分页获取访客访问明细")
    @RequestMapping(path = "/getVisitorSessionList", method = RequestMethod.POST)
    public GetVisitorSessionListPageResponse getVisitorSessionList(@Valid @RequestBody GetVisitorSessionListPageRequest getVisitorSessionListPageRequest, HttpServletRequest request) {
        return reportService.getVisitorSessionList(getVisitorSessionListPageRequest);
    }

    @Operation(summary = "分页获取访客单次访问的页面明细")
    @RequestMapping(path = "/getVisitorSessionUriList", method = RequestMethod.POST)
    public GetVisitorSessionUriListPageResponse getVisitorSessionUriList(@Valid @RequestBody GetVisitorSessionUriListPageRequest getVisitorSessionUriListPageRequest, HttpServletRequest request) {
        return reportService.getVisitorSessionUriList(getVisitorSessionUriListPageRequest);
    }

    @Operation(summary = "获取访客基本信息")
    @RequestMapping(path = "/getVisitorDetailinfo", method = RequestMethod.POST)
    public GetVisitorDetailinfoResponse getVisitorDetailinfo(@Valid @RequestBody GetVisitorDetailinfoRequest getVisitorDetailinfoRequest, HttpServletRequest request) {
        return reportService.getVisitorDetailinfo(getVisitorDetailinfoRequest);
    }

	@Operation(summary = "获取活跃用户周期趋势数据")
	@RequestMapping(path = "/getVisitorActiveTrend", method = RequestMethod.POST)
	public GetVisitorBaseTrendResponse getVisitorActiveTrend(@Valid @RequestBody GetVisitorBaseTrendRequest getVisitorBaseTrendRequest, HttpServletRequest request) {
	    return reportService.getVisitorActiveTrend(getVisitorBaseTrendRequest);
	}

	@Operation(summary = "获取回流/沉默用户周期趋势数据")
	@RequestMapping(path = "/getVisitorRevisitAndSilentTrend", method = RequestMethod.POST)
	public GetVisitorBaseTrendResponse getVisitorRevisitAndSilentTrend(@Valid @RequestBody GetVisitorBaseTrendRequest getVisitorBaseTrendRequest, HttpServletRequest request) {
		return reportService.getVisitorRevisitAndSilentTrend(getVisitorBaseTrendRequest);
	}

	@Operation(summary = "获取留存用户周期趋势数据")
	@RequestMapping(path = "/getVisitorRemainTrend", method = RequestMethod.POST)
	public GetVisitorBaseRemainTrendResponse getVisitorRemainTrend(@Valid @RequestBody GetVisitorBaseTrendRequest getVisitorBaseTrendRequest, HttpServletRequest request) {
		return reportService.getVisitorRemainTrend(getVisitorBaseTrendRequest);
	}

	@Operation(summary = "获取流失用户周期趋势数据")
	@RequestMapping(path = "/getVisitorChurnTrend", method = RequestMethod.POST)
	public GetVisitorBaseChurnTrendResponse getVisitorChurnTrend(@Valid @RequestBody GetVisitorBaseTrendRequest getVisitorBaseTrendRequest, HttpServletRequest request) {
		return reportService.getVisitorChurnTrend(getVisitorBaseTrendRequest);
	}

    @Operation(summary = "获取访问日志")
    @RequestMapping(path = "/getLogAnalysisList", method = RequestMethod.POST)
    public GetLogAnalysisListPageResponse getLogAnalysisList(@Valid @RequestBody GetLogAnalysisListPageRequest getLogAnalysisListPageRequest, HttpServletRequest request) {
        return reportService.getLogAnalysisList(getLogAnalysisListPageRequest);
    }

    @Operation(summary = "获取访问日志(按会话ID分组)")
    @RequestMapping(path = "/getLogAnalysisListGroupByEventSessionId", method = RequestMethod.POST)
    public GetLogAnalysisSessionListPageResponse getLogAnalysisListGroupByEventSessionId(@Valid @RequestBody GetLogAnalysisSessionListPageRequest getLogAnalysisSessionListPageRequest, HttpServletRequest request) {
        return reportService.getLogAnalysisListGroupByEventSessionId(getLogAnalysisSessionListPageRequest);
    }
}
