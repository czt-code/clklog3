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

/**
 * sql名词
 * 
 * @author cheng
 *
 */
public abstract class SqlNoun {

	protected String expression;
	protected String alias;
	protected SqlNounType type = null;

	public SqlNounType getType() {
		return type;
	}

	public String getExpression() {
		return expression;
	}

	public String getAlias() {
		return alias;
	}

	public void setExpression(String expression) {
		this.expression = expression;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public boolean requireAlias() {
		return this.alias != null;
	}

	public String toSql() {
		if (!StringUtils.hasText(getAlias())) {
			return getExpression();
		}
		return getExpression() + " AS " + getAlias();
	}

}
