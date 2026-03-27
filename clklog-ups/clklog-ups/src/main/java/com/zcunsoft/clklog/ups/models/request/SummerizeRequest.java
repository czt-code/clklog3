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

package com.zcunsoft.clklog.ups.models.request;

import javax.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Schema(description = "预估标签人数参数")
@Getter
@Setter
public class SummerizeRequest {

	@Schema(description = "数据所属项目", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotNull(message="所属项目不能为空")
	String projectName;
	
	@Schema(description = "计算规则", example = "JSON规则{\"x\":\"bb\"}")
	@NotNull(message="计算规则不能为空")
	String formula;

	@Schema(description = "创建方式", example = "自定义标签值")
	@NotNull(message="标签类型不能为空")
	String createType;	
	
}
