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

import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.NotEmpty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 漏斗信息
 */
@Data
public class Funnel {

	/**
	 * 漏斗名称
	 */
	@Schema(description = "漏斗名称")
	private String name;

	/**
	 * 漏斗层
	 */
	@Schema(description = "漏斗层")
	private List<FunnelLayer> steps = new ArrayList<>();

	/**
	 * 窗口
	 */
	@Schema(description = "窗口")
	private FunnelWindow window;

	/**
	 * 项目编码
	 */
	@Schema(description = "项目编码")
	@NotEmpty(message = "项目编码不能为空")
	private String projectName;

}
