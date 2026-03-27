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

package com.zcunsoft.clklog.ups.models.rules;

import javax.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 自定义标签描述
 * 
 * @author cheng
 *
 */
@Schema(description = "自定义标签描述")
@Data
public class CustomTaggingLayer {

	/**
	 * 子筛选的关系
	 */
	@Schema(description = "子筛选的关系")
	@NotNull(message = "子筛选的关系不能为空")
	private String relation;

	/**
	 * 分层名称
	 */
	@Schema(description = "标签名称")
	private String name;

	/**
	 * 标签筛选条件
	 */
	@Schema(description = "标签筛选条件")
	private CustomTaggingFilter rules;

}
