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

import java.util.ArrayList;
import java.util.List;

import org.springframework.util.CollectionUtils;

import com.zcunsoft.clklog.sql.utils.SqlFragments;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Join {

	private Table left;

	private Table right;

	private JoinType joinType = JoinType.LEFT;

	private List<JoinCondition> conditions = new ArrayList<>();

	public String toSql() {
		if (joinType == null || right == null) {
			throw new IllegalArgumentException("连接表不能为空");
		}
		StringBuilder sb = new StringBuilder(joinType.getSql());
		sb.append(right.toSql());
		if (!JoinType.CARTESIAN.equals(joinType)) {
			sb.append(SqlFragments.ON);

			for (int i = 0; i < conditions.size(); i++) {
				if (i > 0)
					sb.append(SqlFragments.AND);
				sb.append(toSql(conditions.get(i)));
			}
		}
		return sb.toString();
	}

	private String toSql(JoinCondition condition) {
		if (left.requireAlias() && condition.getLeftExpression().indexOf(".") < 0) {
			condition.setLeftExpression(left.getAlias() + "." + condition.getLeftExpression());
		}
		if (right.requireAlias() && condition.getRightExpression().indexOf(".") < 0) {
			condition.setRightExpression(right.getAlias() + "." + condition.getRightExpression());
		}
		return condition.toSql();
	}

}
