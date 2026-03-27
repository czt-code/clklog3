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

package com.zcunsoft.clklog.sql.builder;

import org.apache.commons.lang3.StringUtils;

import com.zcunsoft.clklog.sql.enums.AttrDataType;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.models.Condition;

/**
 * 用户属性条件构造器
 * 
 * @author cheng
 *
 */
public class UserTagConditionSqlBuilder implements ConditionSqlBuilder {

	private final Condition condition;
	private final String valueField;

	private UserTagConditionSqlBuilder(Condition condition) {
		this.condition = condition;
		if (StringUtils.isEmpty(condition.getDataType())) {
			throw new IllegalArgumentException(condition.getField() + "缺少数据类型");
		}
		this.valueField = "value_" + condition.getDataType().toLowerCase();
	}

	public static UserTagConditionSqlBuilder from(Condition condition) {
		return new UserTagConditionSqlBuilder(condition);
	}

	@Override
	public String build() {
		String conditionSql = String.format("%s.tag_name = '%s' AND ", condition.getProperty().getAlias(),
				condition.getField());

		if (StringUtils.isNotBlank(condition.getField())) {
			String dataType = condition.getDataType();
			if (AttrDataType.STRING.getValue().equalsIgnoreCase(dataType)) {
				conditionSql += buildStringAttrCondition();
			} else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(dataType)) {
				conditionSql += buildDateTimeAttrCondition();
			} else if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType)) {
				conditionSql += buildNumberAttrCondition();
			} else if (AttrDataType.BOOL.getValue().equalsIgnoreCase(dataType)) {
				conditionSql += buildBoolAttrCondition();
			}
		}
		return conditionSql;
	}

	@Override
	public String getExpression() {
		return (StringUtils.isNotEmpty(condition.getProperty().getAlias()) ? condition.getProperty().getAlias()
				: SqlConsts.TB_USER_TAGS) + "." + valueField;
	}

	@Override
	public String isSet() {
		AttrDataType dataType = AttrDataType.parse(condition.getDataType());
		switch (dataType) {
		case NUMBER:
			return getExpression() + " > 0";
		case STRING:
			return getExpression() + " <> ''";
		default:
			return getExpression() + " > ''";
		}
	}

	@Override
	public String isNotSet() {
		AttrDataType dataType = AttrDataType.parse(condition.getDataType());
		switch (dataType) {
		case NUMBER:
			return getExpression() + " = 0";
		default:
			return getExpression() + " = ''";
		}
	}

	@Override
	public Condition getCondition() {
		return condition;
	}

}
