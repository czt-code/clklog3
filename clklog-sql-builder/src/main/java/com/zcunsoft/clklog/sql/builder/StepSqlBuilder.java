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
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.builder.models.BetweenFilter;
import com.zcunsoft.clklog.sql.builder.models.JoinCondition;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.FieldType;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.models.BaseFilter;
import com.zcunsoft.clklog.sql.models.Condition;
import com.zcunsoft.clklog.sql.models.Step;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 单层漏斗sql构建器
 */
public class StepSqlBuilder {

	/**
	 * 以步骤初始化
	 *
	 * @param step       单层步骤
	 * @param layerIndex 层索引
	 * @return builder示例
	 */
	public static StepSqlBuilder from(Step step, int layerIndex) {
		return new StepSqlBuilder(step, layerIndex);
	}

	private final Step step;
	private final String stepAlias;
	private BetweenFilter betweenFilter;
	private List<SelectColumn> selectColumns = new ArrayList<>(Arrays.asList(new SelectColumn(SqlConsts.COL_USER_ID),
			new SelectColumn("log_time"), new SelectColumn("event_name")));
	private SelectColumn measureColumn;
	private List<SelectColumn> groupingColumns = new ArrayList<>();
	private SelectColumn relevanceColumn;

	private final Integer layerIndex;

	protected StepSqlBuilder(Step step, int layerIndex) {
		this.step = step;
		this.stepAlias = "l" + layerIndex;
		this.layerIndex = layerIndex;
		if (StringUtils.hasText(step.getRelevanceField())) {
			relaventBy(step.getRelevanceField());
		}
	}

	/**
	 * 设置时间点过滤filter
	 * 
	 * @param betweenFilter
	 * @return
	 */
	public StepSqlBuilder between(BetweenFilter betweenFilter) {
		this.betweenFilter = betweenFilter;
		return this;
	}

	/**
	 * 设置起始结束时间
	 * 
	 * @param after  起始时间
	 * @param before 结束时间
	 * @return
	 */
	public StepSqlBuilder between(String after, String before) {
		this.betweenFilter = new BetweenFilter(after, before);
		return this;
	}

	/**
	 * 构建方法
	 *
	 * @return 单层sql
	 */
	public SelectBuilder build() {
		if (Objects.isNull(step)) {
			throw new IllegalArgumentException("参数不能为空值");
		}
//		// 添加度量值字段至待提取字段
//		if(measureColumn!=null) {
//			selectColumns.add(measureColumn);
//		}
//		// 添加维度字段至待提取字段
//		selectColumns.addAll(groupingColumns);
//		if (!Objects.isNull(relevanceColumn)) {
//			// 添加关联字段至待提取字段
//			selectColumns.add(relevanceColumn);
//		}
//		if(groupingColumns.size()>0) {
//		ssb.groupBy(selectColumnSql, selectSql)
//	}
		String leAlias = SqlConsts.TB_LOG_EVENT + layerIndex;
		String luAlias = SqlConsts.TB_LOG_USER + layerIndex;
		boolean joinLogUser = decorateConditions(leAlias, luAlias);
		SelectBuilder ssb = SelectBuilder.from(new Table(EventStorage.PLACEHOLDER_LOG_EVENT, leAlias))
				.select(selectColumns).and("project_name = :projectName")
				.and("event_name ='" + step.getEventName() + "'").and(betweenFilter.applyTo("stat_date"))
				.and(step.getFilter());
		if (joinLogUser) {
			ssb.join(JoinBuilder.from(leAlias).leftJoin(new Table(EventStorage.PLACEHOLDER_LOG_USER, luAlias))
					.on(JoinCondition.equals(leAlias + ".user_id", luAlias + ".user_id")).build());
		}
		return ssb;
	}

	/**
	 * 提取字段
	 *
	 * @param fieldName 字段名
	 * @param alias     提取后的别名（为空值时即为字段名）
	 * @return this
	 */
	public StepSqlBuilder byField(String fieldName, String alias) {
		SelectColumn column = new SelectColumn(fieldName,
				globalAlias((StringUtils.hasText(alias) ? alias : fieldName)));
		groupingColumns.add(column);
		return this;
	}

	/**
	 * 以事件属性分组
	 *
	 * @param propertyName 属性名称
	 * @param dataType     数据类型
	 * @param alias        别名
	 * @return this
	 */
	public StepSqlBuilder byProperty(String propertyName, String dataType, String alias) {
		SelectColumn column = new SelectColumn(
				SqlFragments.jsonExtract(propertyName, dataType, SqlConsts.COL_EVENT_PROP), globalAlias(alias));
		groupingColumns.add(column);
		return this;
	}

	/**
	 * 为过滤条件增加集合别名
	 * 
	 * @param logEventAlias 事件表别名
	 * @param logUserAlias  用户表别名
	 * @return 是否需要join用户表
	 */
	private boolean decorateConditions(String logEventAlias, String logUserAlias) {
		boolean joinLogUser = false;
		for (BaseFilter bf : step.getFilter().getFilters()) {
			for (Condition c : bf.getConditions()) {
				if (FieldType.Event.getValue().equalsIgnoreCase(c.getFieldType()))
					c.setCollectionAlias(logEventAlias);
				else if (FieldType.User.getValue().equalsIgnoreCase(c.getFieldType())) {
					c.setCollectionAlias(logUserAlias);
					joinLogUser = true;
				}
			}
		}
		return joinLogUser;
	}

	/**
	 * 提取事件属性
	 *
	 * @param propertyName 属性名
	 * @param dataType     数据类型
	 * @param alias        别名
	 * @return this
	 */
	public StepSqlBuilder extract(String propertyName, String dataType, String alias) {
		SelectColumn column = new SelectColumn(
				SqlFragments.jsonExtract(propertyName, dataType, SqlConsts.COL_EVENT_PROP), globalAlias(alias));
		selectColumns.add(column);
		return this;
	}

	/**
	 * 为alias附层别名
	 * 
	 * @param field 列名
	 * @param alias 别名
	 * @return 附层别名的列别名
	 */
	private String globalAlias(String alias) {
		return stepAlias + "_" + alias;
	}

	/**
	 * 设置度量值
	 *
	 * @param measurement 度量值
	 * @return this
	 */
	public StepSqlBuilder measure(String expression, String alias) {
		if (!StringUtils.hasText(expression)) {
			throw new IllegalArgumentException("指标项不能为空值");
		}
		this.measureColumn = StringUtils.hasText(alias) ? new SelectColumn(expression, alias)
				: new SelectColumn(expression);
		return this;
	}

	/**
	 * 提取关联属性
	 *
	 * @param fieldName 关联属性名
	 * @return this
	 */
	public StepSqlBuilder relaventBy(String fieldName) {
		relevanceColumn = new SelectColumn(SqlFragments.jsonExtract(fieldName, "String", SqlConsts.COL_EVENT_PROP),
				SqlConsts.ALIAS_RELEVANCE);
		return this;
	}

}
