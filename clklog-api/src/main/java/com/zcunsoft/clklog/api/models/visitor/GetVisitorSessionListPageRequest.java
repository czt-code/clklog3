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

package com.zcunsoft.clklog.api.models.visitor;

import javax.validation.constraints.NotEmpty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "分页获取用户访问列表的请求")
@Data
public class GetVisitorSessionListPageRequest {

	/**
	 * 页码
	 */
	@Schema(description = "页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	private int pageNum;

	/**
	 * 页长
	 */
	@Schema(description = "页长", requiredMode = Schema.RequiredMode.REQUIRED, example = "50")
	private int pageSize;

	/**
	 * 项目编码
	 */
	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
	@NotEmpty(message = "项目编码不能为空")
	private String projectName;

	/**
	 * 用户ID
	 */
	@Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8609475f862bd2cc")
	private String distinctId;
}
