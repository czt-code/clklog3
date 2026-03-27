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

package com.zcunsoft.clklog.sql.utils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import com.zcunsoft.clklog.sql.builder.BaseFilterSqlBuilder;
import com.zcunsoft.clklog.sql.enums.AttrDataType;
import com.zcunsoft.clklog.sql.enums.TimeType;
import com.zcunsoft.clklog.sql.models.Filter;
//import com.zcunsoft.clklog.sql.models.FunnelWindow;

/**
 * The type Sql fragments.
 */
public final class SqlFragments {

	public static final String AS = " AS ";
	public static final String BY = " BY ";
	public static final String COMMA = ",";
	public static final String SELECT = " SELECT ";
	public static final String FROM = " FROM ";
	public static final String WHERE = " WHERE ";
	public static final String GROUP_BY = " GROUP BY ";
	public static final String ORDER_BY = " ORDER BY ";
	public static final String LIMIT = " LIMIT ";
	public static final String GROUP_BY_GROUPING_SETS = " GROUP BY GROUPING SETS ";
	public static final String AND = " AND ";
	public static final String ON = " ON ";
	public static final String GE = " >= ";
	public static final String GT = " > ";
	public static final String LE = " <= ";
	public static final String LT = " < ";
	public static final String UNION_ALL = " UNION ALL ";
	public static final String INTERSECT = " INTERSECT ";
	public static final String EMPTY_STRING = "";

	/**
	 * And string.
	 *
	 * @param filterFragment the filter fragment
	 * @return the string
	 */
	public static String and(String filterFragment) {
		return String.format(" AND (%s)", filterFragment);
	}

	/**
	 * Collection as string.
	 *
	 * @param collectionSql the collection sql
	 * @param alias         the alias
	 * @return the string
	 */
	public static String collectionAs(String collectionSql, String alias) {
		return String.format("(%s) AS %s", collectionSql, alias);
	}

	/**
	 * Column with collection string.
	 *
	 * @param column          the column
	 * @param collectionAlias the collection alias
	 * @return the string
	 */
	public static String column(String column, String collectionAlias) {
		return StringUtils.isNotBlank(collectionAlias) ? String.format("%s.%s", collectionAlias, column) : column;
	}

	/**
	 * Column with collection string.
	 *
	 * @param column          the column
	 * @param collectionAlias the collection alias
	 * @return the string
	 */
	public static String columnAs(String column, String alias, String collectionAlias) {
		return StringUtils.isNotBlank(collectionAlias) ? String.format("%s.%s AS %s", collectionAlias, column, alias)
				: String.format("%s AS %s", column, alias);
	}

	/**
	 * Count
	 *
	 * @param expression the expression
	 * @param alias      the alias
	 * @return the string
	 */
	public static String count(String expression, String alias) {
		return String.format("count(%s) AS %s", expression, alias);
	}

	/**
	 * Count distinct string.
	 *
	 * @param expression the expression
	 * @param alias      the alias
	 * @return the string
	 */
	public static String countDistinct(String expression, String alias) {
		return String.format("countDistinct(%s) AS %s", expression, alias);
	}

	/**
	 * 增减日期
	 * 
	 * @param expression 表达式
	 * @param unit       单位
	 * @param numeral    数字
	 * @return
	 */
	public static String dateAdd(String expression, TimeType unit, Long numeral) {
		return String.format("date_add(%s, %d, %s)", unit.name(), numeral, expression);
	}

	/**
	 * Expression as string.
	 *
	 * @param expression the expression
	 * @param alias      the alias
	 * @return the string
	 */
	public static String expressionAs(String expression, String alias) {
		return String.format("%s AS %s", expression, alias);
	}

	/**
	 * 格式化日期
	 * 
	 * @param time   datetime表达式
	 * @param format 格式
	 * @return 字符串
	 */
	public static String formatDatetime(String time, String format) {
		return String.format("formatDateTime(%s, '%s')", time, format);
	}

	/**
	 * 格式化为yyyy-mm-dd
	 * 
	 * @param time datetime表达式
	 * @return 字符串
	 */
	public static String formatYMD(String time) {
		return formatDatetime(time, "%Y-%m-%d");
	}

	@SafeVarargs
	public static String groupByGroupingSets(List<String>... groupingSets) {
		List<String> groupingSetSqls = Arrays.stream(groupingSets).map(gs -> "(" + String.join(",", gs) + ")")
				.collect(Collectors.toList());
		return String.format(" GROUP BY GROUPING SETS (%s)", String.join(",", groupingSetSqls));
	}

	/**
	 * 分组别名
	 * 
	 * @param fields 分组字段集合
	 * @param alias  别名
	 * @return sql片段
	 */
	public static String groupingAs(List<String> fields, String alias) {
		if (CollectionUtils.isEmpty(fields)) {
			return EMPTY_STRING;
		}
		return String.format(" GROUPING (%s) AS %s", String.join(",", fields), alias);
	}

	/**
	 * 构建条件判断
	 * 
	 * @param expression 条件表达式
	 * @param then       符合条件时取值
	 * @param elseVal    否则取值
	 * @return sql片段
	 */
	public static String ifThen(String expression, String then, String elseVal) {
		return String.format("If(%s, %s, %s)", expression, then, elseVal);
	}

	/**
	 * Json extract string.
	 *
	 * @param propertyName the property name
	 * @param dataType     the data type
	 * @param columnName   the column name
	 * @return the string
	 */
	public static String jsonExtract(String propertyName, String dataType, String columnName) {
		return String.format("JSONExtract(%s, '%s', '%s')", columnName, propertyName,
				AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType) ? "Float32" : "String");
	}

	/**
	 * 提取json类型字段属性
	 *
	 * @param propertyName the property name
	 * @param dataType     the data type
	 * @param columnName   the column name
	 * @return the string
	 */
	public static String jsonPropery(String propertyName, String dataType, String columnName) {
//		return String.format("cast(%s.`%s` AS %s)", columnName, propertyName, dataType);
		return String.format("%s.`%s`", columnName, propertyName);
	}

	/**
	 * 限制返回行数
	 * 
	 * @param limit 限制
	 * @return sql片段
	 */
	public static String limit(int limit) {
		return String.format(" LIMIT %d", limit);
	}

	/**
	 * clickhouse toString function
	 * 
	 * @param expression
	 * @param alias
	 * @return
	 */
	public static String toString(String expression, String alias) {
		return String.format("toString(%s) AS %s", expression, alias);
	}

	/**
	 * Where string.
	 *
	 * @param filter the filter
	 * @return the string
	 */
	public static String where(Filter filter) {
		String filterSql;
		if (filter != null && StringUtils.isNotBlank(filterSql = BaseFilterSqlBuilder.from(filter).build().getSql())) {
			return String.format(" WHERE (%s) ", filterSql);
		} else {
			return "";
		}
	}

}
