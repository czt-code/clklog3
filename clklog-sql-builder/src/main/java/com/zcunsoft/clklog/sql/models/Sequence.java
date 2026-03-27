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

package com.zcunsoft.clklog.sql.models;

import java.util.ArrayList;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 行为序列
 */
@Schema(description = "行为序列")
@Getter
@Setter
public class Sequence {

	/**
	 * 名称
	 */
	@Schema(description = "名称")
	private String name;

	/**
	 * 行为序列
	 */
	@Schema(description = "行为序列")
	private List<Step> steps = new ArrayList<>();
	
	/**
	 * 起始时间
	 */
	@Schema(description = "起始时间")
	private String earlistTime;

	/**
	 * 结束时间
	 */
	@Schema(description = "结束时间")
	private String latestTime;
	
}
