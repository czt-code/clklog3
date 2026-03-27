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

package com.zcunsoft.clklog.api.services;

import com.zcunsoft.clklog.api.models.eventanalysis.CustomAnalysis;
import com.zcunsoft.clklog.api.models.eventanalysis.FlatFunnelResponse;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelAnalysis;
import com.zcunsoft.clklog.api.models.eventanalysis.GetCustomAnalysisResponse;

/**
 * 自定义事件分析服务接口
 */
public interface IEventCustomAnalysisService {

	/**
	 * 自定义事件分析
	 *
	 * @param customAnalysis 事件自定义分析请求
	 * @return 自定义事件分析结果
	 */
	GetCustomAnalysisResponse customAnalysis(CustomAnalysis customAnalysis);

	/**
	 * 漏斗分析
	 *
	 * @param funnelAnalysis 漏斗请求模型
	 * @param instanceId     异步任务id
	 * @return 漏斗分析返回模型
	 */
	FlatFunnelResponse funnelAnalysis(FunnelAnalysis funnelAnalysis, String instanceId);

}
