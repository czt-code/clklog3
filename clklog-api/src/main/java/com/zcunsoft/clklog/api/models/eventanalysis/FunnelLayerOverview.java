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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 漏斗上层概要
 */
@Getter
@Setter
public class FunnelLayerOverview  implements Serializable{

	/**
	 *
	 */
	private static final long serialVersionUID = 7103324548275822357L;

	/**
	 * 单层转化数
	 */
	@Schema(description = "单层转化数")
	private long convertedUser = 0;

	/**
	 * 单层转化率
	 */
	@Schema(description = "单层转化率")
	private Float conversionRate = 0f;

	/**
	 * 截止本层转化率
	 */
	@Schema(description = "截止本层转化率")
	private Float completionRate = 0f;

}
