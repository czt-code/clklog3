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

package com.zcunsoft.clklog.sql.builder.models;

import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.enums.SortType;

public class OrderByColumn extends SqlNoun {

	private SortType sortType = SortType.ASC;

	public OrderByColumn(String expression, SortType sortType) {
		if (!StringUtils.hasText(expression)) {
			throw new RuntimeException("分组表达式不能为空");
		}
		super.type = SqlNounType.EXPRESSION;
		super.expression = expression;
		if (sortType != null) {
			this.sortType = sortType;
		}
	}

	public OrderByColumn(String expression, String collectionAlias, SortType sortType) {
		this(expression, sortType);
		super.alias = collectionAlias;
	}

	@Override
	public String toSql() {
		if (!StringUtils.hasText(getAlias())) {
			return getExpression() + " " + sortType.name();
		}
		return getAlias() + "." + getExpression() + " " + sortType.name();
	}

	public SortType getSortType() {
		return sortType;
	}

	public void setSortType(SortType sortType) {
		this.sortType = sortType;
	}

}
