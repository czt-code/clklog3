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

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import com.zcunsoft.clklog.sql.builder.models.Join;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.FieldType;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.models.BaseFilter;
import com.zcunsoft.clklog.sql.models.BuildBaseFilterSql;
import com.zcunsoft.clklog.sql.models.BuildFilterSql;
import com.zcunsoft.clklog.sql.models.Condition;
import com.zcunsoft.clklog.sql.models.Filter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BaseFilterSqlBuilder implements FilterSqlBuilder {

	private final Filter filter;
	private final List<Table> requireJoins = new ArrayList<>();

	private BaseFilterSqlBuilder(Filter filter) {
		this.filter = filter;
	}

	public static BaseFilterSqlBuilder from(Filter filter) {
		return new BaseFilterSqlBuilder(filter);
	}

	public BuildFilterSql build() {
		String filterSql = "";
		List<String> filterSqlList = new ArrayList<>();
		List<String> fieldTypeList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(filter.getFilters())) {
			for (BaseFilter baseFilter : filter.getFilters()) {
				BuildBaseFilterSql buildBaseFilterSql = buildBaseFilter(baseFilter);
				fieldTypeList.addAll(buildBaseFilterSql.getFieldType());
				filterSqlList.add(buildBaseFilterSql.getSql());
			}
		}

		if (!filterSqlList.isEmpty()) {
			if (StringUtils.isNotBlank(filter.getRelation())) {
				filterSql = String.join(" " + filter.getRelation() + " ", filterSqlList);
			} else {
				filterSql = filterSqlList.get(0);
			}
		}
		BuildFilterSql buildFilterSql = new BuildFilterSql();
		buildFilterSql.setSql(filterSql);
		buildFilterSql.setFieldType(fieldTypeList);
		buildFilterSql.setRequireJoins(requireJoins);
		return buildFilterSql;
	}

	private BuildBaseFilterSql buildBaseFilter(BaseFilter filter) {
		String conditionSql = "";
		List<String> conditionSqlList = new ArrayList<>();
		List<Condition> conditionList = filter.getConditions();
		List<String> fieldTypeList = new ArrayList<>();
		for (Condition condition : conditionList) {
			fieldTypeList.add(condition.getFieldType());
			conditionSqlList.add(mapBuilder(condition).build());
		}

		if (!conditionSqlList.isEmpty()) {
			if (StringUtils.isNotBlank(filter.getRelation())) {
				conditionSql = String.join(" " + filter.getRelation() + " ", conditionSqlList);
			} else {
				conditionSql = conditionSqlList.get(0);
			}
		}
		BuildBaseFilterSql buildBaseFilterSql = new BuildBaseFilterSql();
		buildBaseFilterSql.setSql(conditionSql);
		buildBaseFilterSql.setFieldType(fieldTypeList);
		return buildBaseFilterSql;
	}

	private ConditionSqlBuilder mapBuilder(Condition condition) {
		FieldType fieldType = FieldType.parse(condition.getFieldType());
		if (fieldType == null) {
			throw new IllegalArgumentException("条件字段类型不能为空");
		}
		switch (fieldType) {
		case User:
			return UserPropertyConditionSqlBuilder.from(condition);
		case USER_TAG: {
			String alias = "ut_" + requireJoins.size();
			condition.getProperty().setAlias(alias);
			requireJoins.add(new Table(SqlConsts.TB_USER_TAGS, alias));
			return UserTagConditionSqlBuilder.from(condition);
		}
		case USER_GROUP: {
			String alias = "ug_" + requireJoins.size();
			condition.getProperty().setAlias(alias);
			requireJoins.add(new Table(SqlConsts.TB_USER_GROUPS, alias));
			return UserGroupConditionSqlBuilder.from(condition);
		}
		default:
			return EventPropertyConditionSqlBuilder.from(condition);
		}
	}

}
