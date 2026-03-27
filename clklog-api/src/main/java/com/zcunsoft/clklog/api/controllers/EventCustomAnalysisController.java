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

import com.zcunsoft.clklog.api.models.eventanalysis.CustomAnalysis;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelAnalysis;
import com.zcunsoft.clklog.api.models.eventanalysis.GetCustomAnalysisResponse;
import com.zcunsoft.clklog.api.models.task.TaskProgress;
import com.zcunsoft.clklog.api.services.IAsyncTaskService;
import com.zcunsoft.clklog.api.services.IEventCustomAnalysisService;
import com.zcunsoft.clklog.common.model.ResponseBase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 事件自定义分析
 */
@RestController
@RequestMapping(path = "eventanalysis")
@Tag(name = "事件自定义分析", description = "事件自定义分析")
public class EventCustomAnalysisController {

	@Resource
	IEventCustomAnalysisService eventCustomAnalysisService;

	@Resource
	IAsyncTaskService asyncTaskService;

	@Operation(summary = "自定义分析")
	@RequestMapping(path = "/customAnalysis", method = RequestMethod.POST)
	public GetCustomAnalysisResponse customAnalysis(@Valid @RequestBody CustomAnalysis customAnalysis,
			HttpServletRequest request) {
		return eventCustomAnalysisService.customAnalysis(customAnalysis);
	}

	/**
	 * 漏斗分析（异步）
	 *
	 * @param funnelAnalysis 漏斗请求模型
	 * @return 分析结果
	 */
	@Operation(summary = "漏斗分析")
	@RequestMapping(path = "/funnelAnalysis", method = RequestMethod.POST)
	public ResponseBase<TaskProgress> funnelAnalysis(@Valid @RequestBody FunnelAnalysis funnelAnalysis) {
		return ResponseBase.ok(asyncTaskService
				.run(instanceId -> eventCustomAnalysisService.funnelAnalysis(funnelAnalysis, instanceId)));
	}

}
