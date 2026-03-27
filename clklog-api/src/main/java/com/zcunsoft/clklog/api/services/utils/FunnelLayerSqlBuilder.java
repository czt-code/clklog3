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
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.zcunsoft.clklog.api.models.eventanalysis.BuildFilterSql;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelLayer;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelWindow;
import com.zcunsoft.clklog.api.sql.model.FunnelLayerSql;
import com.zcunsoft.clklog.api.sql.model.FunnelMeasurement;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 单层漏斗sql构建器
 */
@Deprecated
public class FunnelLayerSqlBuilder {

	private final FunnelLayer funnelLayer;
	private FunnelWindow funnelWindow;
	private List<SelectColumn> selectColumns = new ArrayList<>(
			Arrays.asList(new SelectColumn(FunnelSqlConstant.USER_ID), new SelectColumn("log_time")));
	private SelectColumn measureColumn;
	private List<SelectColumn> groupingColumns = new ArrayList<>();
	private SelectColumn relevanceColumn;
	private final Integer layerIndex;

	private FunnelLayerSqlBuilder(FunnelLayer funnelLayer, int layerIndex) {
		this.funnelLayer = funnelLayer;
		this.layerIndex = layerIndex;
		if (StringUtils.isNotBlank(funnelLayer.getRelevanceField())) {
			relaventBy(funnelLayer.getRelevanceField());
		}
	}

	/**
	 * 以漏斗层定义初始化
	 *
	 * @param funnelLayer	单层漏斗查询模型
	 * @param layerIndex	漏斗层索引
	 * @return	builder示例
	 */
	public static FunnelLayerSqlBuilder from(FunnelLayer funnelLayer, int layerIndex) {
		return new FunnelLayerSqlBuilder(funnelLayer, layerIndex);
	}

	/**
	 * 设置窗口期
	 *
	 * @param funnelWindow	漏斗窗口期
	 * @return	this
	 */
	public FunnelLayerSqlBuilder withIn(FunnelWindow funnelWindow) {
		this.funnelWindow = funnelWindow;
		return this;
	}

	/**
	 * 设置度量值
	 *
	 * @param measurement	度量值
	 * @return	this
	 */
	public FunnelLayerSqlBuilder measure(FunnelMeasurement measurement) {
		if (Objects.isNull(measurement)) {
			throw new IllegalArgumentException("指标项不能为空值");
		}
		this.measureColumn = new SelectColumn(measurement.getExpression(), measurement.getAlias());
		return this;
	}

	/**
	 * 提取字段
	 *
	 * @param fieldName 字段名
	 * @param alias     提取后的别名（为空值时即为字段名）
	 * @return this
	 */
	public FunnelLayerSqlBuilder byField(String fieldName, String alias) {
		SelectColumn column = new SelectColumn(fieldName, alias);
		column.setGlobal(true);
		groupingColumns.add(column);
		return this;
	}

	/**
	 * 以事件属性分组
	 *
	 * @param propertyName	属性名称
	 * @param dataType	数据类型
	 * @param alias	别名
	 * @return	this
	 */
	public FunnelLayerSqlBuilder byProperty(String propertyName, String dataType, String alias) {
		SelectColumn column = new SelectColumn(
				SqlFragments.jsonExtract(propertyName, dataType, FunnelSqlConstant.EVENT_PROP_FIELD), alias);
		column.setGlobal(true);
		groupingColumns.add(column);
		return this;
	}

	/**
	 * 提取事件属性
	 *
	 * @param propertyName	属性名
	 * @param dataType	数据类型
	 * @param alias	别名
	 * @return	this
	 */
	public FunnelLayerSqlBuilder extract(String propertyName, String dataType, String alias) {
		SelectColumn column = new SelectColumn(
				SqlFragments.jsonExtract(propertyName, dataType, FunnelSqlConstant.EVENT_PROP_FIELD), alias);
		column.setGlobal(true);
		selectColumns.add(column);
		return this;
	}

	/**
	 * 提取关联属性
	 *
	 * @param fieldName	关联属性名
	 * @return	this
	 */
	public FunnelLayerSqlBuilder relaventBy(String fieldName) {
		relevanceColumn = new SelectColumn(
				SqlFragments.jsonExtract(fieldName, "String", FunnelSqlConstant.EVENT_PROP_FIELD),
				FunnelSqlConstant.TRACE_ID);
		return this;
	}

	/**
	 * Log date add string.
	 *
	 * @param expression   the expression
	 * @param funnelWindow the funnel window
	 * @return the string
	 */
	private static String logDateAdd(String expression, FunnelWindow funnelWindow) {
		if (funnelWindow.getNumeral() <= 0) {
			// 小于等于0的数视为当天
			return String.format("toDateTime(date_add(DAY , 1, %s))", expression);
		}
		return String.format("date_add(%s, %d, %s)", funnelWindow.getUnit().name(), funnelWindow.getNumeral(),
				expression);
	}
	
	/**
	 * 构建方法
	 *
	 * @return 单层漏斗sql
	 */
	public FunnelLayerSql build() {
		if (Objects.isNull(funnelLayer) || Objects.isNull(funnelWindow) || Objects.isNull(measureColumn)) {
			throw new IllegalArgumentException("参数不能为空值");
		}
		final String funnelAlias = "l" + layerIndex;

		String statDateLE = ":beforeDate";
		if (Integer.valueOf(0).equals(layerIndex)) {
			// 首层漏斗需要提取窗口期限字段
			selectColumns.add(new SelectColumn(logDateAdd("log_time", funnelWindow), "log_limit"));
			// 首层漏斗提取日期
			byField("toString(stat_date)", FunnelSqlConstant.DIM_DATE_ALIAS);
		} else {
			// 非首层漏斗截止日期补时窗口时间
			statDateLE = ":beforeDateWithWindow";
		}
		// 添加度量值字段至待提取字段
		selectColumns.add(measureColumn);
		// 添加维度字段至待提取字段
		selectColumns.addAll(groupingColumns);
		if (!Objects.isNull(relevanceColumn)) {
			// 添加关联字段至待提取字段
			selectColumns.add(relevanceColumn);
		}
		String selectColumnSql = String.join(",",
				selectColumns.stream().map(c -> c.toSql()).collect(Collectors.toList()));
		BuildFilterSql buildFilterSql = FilterSqlBuilder.from(funnelLayer.getFilter()).build();

		FunnelLayerSql ret = new FunnelLayerSql();
		ret.setAlias(funnelAlias);
		ret.setSelectColumns(selectColumns.toArray(new SelectColumn[0]));
		ret.setMeasureColumn(measureColumn);
		String selectSql = String.format("SELECT %1$s FROM log_event"
				+ " WHERE project_name = :projectName and stat_date >= :afterDate and stat_date <= %2$s and event_name ='%3$s' %4$s",
				selectColumnSql, statDateLE, funnelLayer.getEventName(),
				StringUtils.isNotBlank(buildFilterSql.getSql()) ? SqlFragments.and(buildFilterSql.getSql()) : "");
		ret.setSelectSql(selectSql);
		ret.setGroupColumns(groupingColumns.toArray(new SelectColumn[0]));
		ret.setRelevanceColumn(relevanceColumn);
		return ret;
	}

}
