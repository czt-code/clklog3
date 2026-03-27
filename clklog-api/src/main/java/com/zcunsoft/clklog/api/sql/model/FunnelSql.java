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

package com.zcunsoft.clklog.api.sql.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.models.Filter;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

import lombok.Getter;
import lombok.Setter;

/**
 * 漏斗sql
 *
 */
@Getter
@Setter
public class FunnelSql {

	/**
	 * 结果集数量上限.
	 */
	public static final int RESULT_SET_LIMIT = 1000;

	/**
	 * 连锁join后的集合sql
	 */
	private String collectionSql;

	/**
	 * 别名
	 */
	private String alias;

	/**
	 * 统计字段集合
	 */
	private SelectColumn[] measureColumns;

	/**
	 * 维度字段集合
	 */
	private SelectColumn[] groupingColumns;

	/**
	 * 全局过滤条件
	 */
	private Filter filter;

	/**
	 * 组装sql
	 *
	 * @param byDimDate 是否按日期分组
	 * @return sql
	 */
	public String assemble(boolean byDimDate) {
		if (measureColumns == null || measureColumns.length == 0) {
			throw new IllegalArgumentException();
		}
		StringBuilder sb = new StringBuilder(SqlFragments.SELECT);
		// 拼接select字段
		sb.append(SqlFragments.countDistinct(measureColumns[0].getAlias(), measureColumns[0].getAlias()));
		for (int i = 1; i < measureColumns.length; i++) {
			sb.append(",");
			sb.append(SqlFragments.countDistinct(measureColumns[i].getAlias(), measureColumns[i].getAlias()));
		}
		String dimDate = FunnelSqlConstant.DIM_DATE_ALIAS;
		List<String> groupingSets = new ArrayList<>();
		for (int i = 0; i < groupingColumns.length; i++) {
			if (!FunnelSqlConstant.DIM_DATE_ALIAS.equals(groupingColumns[i].getAlias())) {
				// 非日期维度
				sb.append(",");
				sb.append(groupingColumns[i].getAlias());
				groupingSets.add(groupingColumns[i].getAlias());
			} else if (byDimDate) {
				// 按日期分组
				sb.append(",");
				sb.append(groupingColumns[i].getAlias());
			} else {
				// 日期汇总
				sb.append(",");
				sb.append(SqlFragments.expressionAs(FunnelSqlConstant.DIM_DATE_ALL_ALIAS,
						FunnelSqlConstant.DIM_DATE_ALIAS));
				dimDate = FunnelSqlConstant.DIM_DATE_ALL_ALIAS;
			}
		}
		if (groupingSets.size() > 0) {
			// 存在非日期维度时添加是否集合字段区分集合行与维度行
			sb.append(",");
			sb.append(SqlFragments.groupingAs(groupingSets, FunnelSqlConstant.GROUPING_TAG));
		}
		sb.append(SqlFragments.FROM);
		sb.append(SqlFragments.collectionAs(collectionSql, alias));

		// 拼接额外过滤条件
		sb.append(SqlFragments.where(filter));

		if (groupingSets.size() > 0) {
			// 存在非日期维度时添加是否集合字段区分集合行与维度行
			groupingSets.add(0, dimDate);
			sb.append(SqlFragments.groupByGroupingSets(Arrays.asList(dimDate), groupingSets));
		}else {
			sb.append(SqlFragments.groupByGroupingSets(Arrays.asList(dimDate)));
		}

		// 限制返回上限
		sb.append(SqlFragments.limit(RESULT_SET_LIMIT));
		return sb.toString();
	}

}
