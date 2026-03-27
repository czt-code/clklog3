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

package com.zcunsoft.clklog.api.services.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.zcunsoft.clklog.api.sql.model.FunnelLayerSql;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 漏斗用户过滤sql构建器
 *
 */
@Deprecated
public class FunnelUserSqlBuilder {

	private final String alias;
	private List<SelectColumn> selectColumns = new ArrayList<>(
			Arrays.asList(new SelectColumn(FunnelSqlConstant.USER_ID)));
	private List<SelectColumn> groupingColumns = new ArrayList<>();
	private boolean valid = false;

	private FunnelUserSqlBuilder(String alias) {
		this.alias = alias;
	}

	public static FunnelUserSqlBuilder withAlias(String alias) {
		return new FunnelUserSqlBuilder(alias);
	}

	/**
	 * 提取用户属性
	 *
	 * @param propertyName 属性名
	 * @param dataType 数据类型
	 * @param alias 别名
	 * @return 漏斗用户过滤sql构建器
	 */
	public FunnelUserSqlBuilder byProperty(String propertyName, String dataType, String alias) {
		SelectColumn column = new SelectColumn(
				SqlFragments.jsonExtract(propertyName, dataType, FunnelSqlConstant.USER_PROP_FIELD), alias);
		column.setGlobal(true);
		groupingColumns.add(column);
		valid |= true;
		return this;
	}

	/**
	 * 提取用户属性
	 *
	 * @param propertyName 属性名
	 * @param dataType 数据类型
	 * @param alias 别名
	 * @return 漏斗用户过滤sql构建器
	 */
	public FunnelUserSqlBuilder extract(String propertyName, String dataType, String alias) {
		SelectColumn column = new SelectColumn(
				SqlFragments.jsonExtract(propertyName, dataType, FunnelSqlConstant.USER_PROP_FIELD), alias);
		column.setGlobal(true);
		selectColumns.add(column);
		valid |= true;
		return this;
	}

	public boolean isValid() {
		return valid;
	}

	public FunnelLayerSql build() {
		// 添加维度字段至待提取字段
		selectColumns.addAll(groupingColumns);
		String selectColumnSql = String.join(",",
				selectColumns.stream().map(c -> c.toSql()).collect(Collectors.toList()));

		FunnelLayerSql ret = new FunnelLayerSql();
		ret.setAlias(alias);
		ret.setSelectColumns(selectColumns.toArray(new SelectColumn[0]));
		String selectSql = String.format("SELECT %1$s FROM log_user final WHERE project_name = :projectName",
				selectColumnSql);
		ret.setSelectSql(selectSql);
		ret.setGroupColumns(groupingColumns.toArray(new SelectColumn[0]));
		return ret;
	}

}
