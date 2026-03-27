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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 漏斗按日统计
 */
@Getter
@Setter
public class FunnelDailyReport implements Serializable {

	/**
	 * for serialization
	 */
	public FunnelDailyReport() {
	}

	/**
	 * 以事件名称列表初始化漏斗层详情
	 * 
	 * @param eventNames 事件名称列表
	 */
	public FunnelDailyReport(List<String> eventNames) {
		this.steps = new ArrayList<>();
		for (int i = 0; i < eventNames.size(); i++) {
			FunnelLayerReport flr = new FunnelLayerReport();
			flr.setEventName(eventNames.get(i));
			steps.add(flr);
		}
	}

	/**
	 *
	 */
	private static final long serialVersionUID = -3475893029467217908L;

	/**
	 * 漏斗层详情
	 */
	@Schema(description = "漏斗层详情")
	private List<FunnelLayerReport> steps;

	/**
	 * 最终转化率
	 */
	@Schema(description = "最终转化率")
	private Float completionRate = 0f;

	/**
	 * 漏斗层概览
	 */
	@Schema(description = "漏斗层概览")
	private List<List<FunnelLayerOverview>> overview = new ArrayList<>();
}
