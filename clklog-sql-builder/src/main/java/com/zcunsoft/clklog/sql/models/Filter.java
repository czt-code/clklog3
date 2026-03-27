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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

import com.zcunsoft.clklog.sql.enums.RelationType;

/**
 * 筛选
 */
@Schema(description = "筛选")
@Data
public class Filter {

	/**
	 * 以and关系初始化基本过滤条件
	 * 
	 * @param baseFilters 基本过滤条件
	 * @return 筛选实例
	 */
	public static Filter and(List<BaseFilter> baseFilters) {
		Filter filter = new Filter();
		filter.relation = RelationType.AND.getValue();
		filter.setFilters(baseFilters);
		return filter;
	}

	/**
	 * 以or关系初始化基本过滤条件
	 * 
	 * @param baseFilters 基本过滤条件
	 * @return 筛选实例
	 */
	public static Filter or(List<BaseFilter> baseFilters) {
		Filter filter = new Filter();
		filter.relation = RelationType.OR.getValue();
		filter.setFilters(baseFilters);
		return filter;
	}

	/**
	 * 子筛选
	 */
	@Schema(description = "子筛选")
	private List<BaseFilter> filters;

	/**
	 * 子筛选的关系
	 */
	@Schema(description = "子筛选的关系")
	private String relation;
}
