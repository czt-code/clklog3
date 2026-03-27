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
import com.zcunsoft.clklog.sql.models.Condition;
import com.zcunsoft.clklog.sql.utils.EventStorage;

/**
 * 用户属性条件构造器
 * 
 * @author cheng
 *
 */
public class UserPropertyConditionSqlBuilder implements ConditionSqlBuilder {

	private final Condition condition;

	private UserPropertyConditionSqlBuilder(Condition condition) {
		this.condition = condition;
	}

	public static UserPropertyConditionSqlBuilder from(Condition condition) {
		return new UserPropertyConditionSqlBuilder(condition);
	}

	@Override
	public String build() {
		String conditionSql = "";

		if (StringUtils.isNotBlank(condition.getField())) {
			String dataType = condition.getDataType();
			if (AttrDataType.STRING.getValue().equalsIgnoreCase(dataType)) {
				conditionSql = buildStringAttrCondition();
			} else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(dataType)) {
				conditionSql = buildDateTimeAttrCondition();
			} else if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType)) {
				conditionSql = buildNumberAttrCondition();
			} else if (AttrDataType.BOOL.getValue().equalsIgnoreCase(dataType)) {
				conditionSql = buildBoolAttrCondition();
			} else if (AttrDataType.LIST.getValue().equalsIgnoreCase(dataType)) {
				conditionSql = buildListAttrCondition();
			}
		}
		return conditionSql;
	}

	@Override
	public String getExpression() {
		return StringUtils.isEmpty(condition.getProperty().getAlias())
				? buildField(condition.getField(), condition.getDataType())
				: condition.getProperty().getAlias();
	}

	@Override
	public String isSet() {
		return "isNotNull(" + EventStorage.userProperty(condition.getField(), null, condition.getCollectionAlias())
				+ ")";
	}

	@Override
	public String isNotSet() {
		return "isNull(" + EventStorage.userProperty(condition.getField(), null, condition.getCollectionAlias()) + ")";
	}

	@Override
	public Condition getCondition() {
		return condition;
	}

	private String buildField(String field, String dataType) {
		if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType)) {
			return EventStorage.userProperty(field, "Float32", condition.getCollectionAlias());
		} else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(dataType)) {
			return EventStorage.userProperty(field, EventStorage.SAFE_DATETIME, condition.getCollectionAlias());
		} else if (AttrDataType.LIST.getValue().equalsIgnoreCase(dataType)) {
			return EventStorage.userProperty(field, null, condition.getCollectionAlias());
		} else {
			return EventStorage.userProperty(field, "String", condition.getCollectionAlias());
		}
	}
}
