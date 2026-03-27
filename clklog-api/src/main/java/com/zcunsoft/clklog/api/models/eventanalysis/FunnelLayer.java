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

import com.zcunsoft.clklog.sql.models.Filter;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 漏斗单层
 */
@Data
public class FunnelLayer {

	/**
	 * 漏斗单层名称
	 */
	@Schema(description = "漏斗单层名称")
	private String customName;

	/**
	 * 事件名称
	 */
	@Schema(description = "事件名称")
	private String eventName;

	/**
	 * 筛选条件
	 */
	@Schema(description = "筛选条件")
	private Filter filter;

	/**
	 * 关联属性
	 */
	@Schema(description = "关联属性")
	private String relevanceField;

}
