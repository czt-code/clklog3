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

import java.util.List;

import javax.validation.constraints.NotNull;

import com.zcunsoft.clklog.sql.models.MeasureCondition;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户行为规则
 * @author cheng
 *
 */
@Schema(description = "用户行为规则")
@Getter
@Setter
public class MeasureFilter {

	/**
	 * 子筛选的关系
	 */
	@Schema(description = "子筛选的关系")
	@NotNull(message = "子筛选的关系不能为空")
	private String relation;

	/**
	 * 行为聚合规则
	 */
	@Schema(description = "行为聚合规则")
	private List<MeasureCondition> measures;

}
