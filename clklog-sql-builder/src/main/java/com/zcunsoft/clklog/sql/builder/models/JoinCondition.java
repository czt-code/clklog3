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

import lombok.Getter;
import lombok.Setter;

/**
 * The type Join condition.
 */
@Getter
@Setter
public class JoinCondition {

	private String leftExpression;

	private String rightExpression;

	/**
	 * 目前无效，只支持等于
	 */
	private String function;

	/**
	 * Equals join condition.
	 *
	 * @param leftExpression  the left expression
	 * @param rightExpression the right expression
	 * @return the join condition
	 */
	public static JoinCondition equals(String leftExpression, String rightExpression) {
		JoinCondition ret = new JoinCondition();
		ret.setLeftExpression(leftExpression);
		ret.setRightExpression(rightExpression);
		return ret;
	}

	/**
	 * To sql string.
	 *
	 * @return the string
	 */
	public String toSql() {
		return leftExpression + "=" + rightExpression;
	}

}
