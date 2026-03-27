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

package com.zcunsoft.clklog.api.sql;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.zcunsoft.clklog.api.models.eventanalysis.FunnelAnalysis;
import com.zcunsoft.clklog.api.sql.model.DimCondition;
import com.zcunsoft.clklog.api.sql.model.DimMetadata;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.WindowFunnel;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;

/**
 * 步增windowFunnel实现
 * 
 * @author cheng
 *
 */
public class CumulativeFunnelSqlBuilder extends WindowFunnelSqlBuilder {

	/**
	 * 构造器
	 * 
	 * @param funnelAnalysis 漏斗查询模型
	 */
	public CumulativeFunnelSqlBuilder(FunnelAnalysis funnelAnalysis) {
		super(funnelAnalysis);
	}

	/**
	 * 构建人次查询
	 * 
	 * @return sql语句
	 */
	@Override
	protected String buildPV() {
		SelectBuilder poolBuilder = initEventPool();
		// 用户属性的过滤条件和维度值不会复制记录，可以先关联
		List<SelectColumn> dimColumns = new ArrayList<>();
		dimColumns.addAll(joinUserDimensions(poolBuilder));

		List<String> slicesAliases = new ArrayList<>();
		poolBuilder = sliceByEvent(poolBuilder, slicesAliases);

		dimColumns.add(new SelectColumn(FunnelSqlConstant.DIM_DATE_ALIAS));
		dimColumns.addAll(joinEventDimensions(poolBuilder));

		List<String> dimGroups = new ArrayList<>();
		dimGroups.add(FunnelSqlConstant.USER_ID);
		for (SelectColumn sc : dimColumns) {
			dimGroups.add(sc.getExpression());
		}
		boolean byTrace = tryJoinTrace(poolBuilder);
		if (byTrace) {
			dimGroups.add(FunnelSqlConstant.TRACE_ID);
		}

		List<List<String>> groupingSets = new ArrayList<>();
		// 添加汇总分组
		for (String sliceAlias : slicesAliases) {
			groupingSets.add(Arrays.asList(FunnelSqlConstant.USER_ID, sliceAlias)); // 单层无维度分组
			List<String> groups = new ArrayList<>(dimGroups);
			groups.add(FunnelSqlConstant.USER_ID);
			groups.add(sliceAlias);
			groupingSets.add(groups); // 单层全维度分组
		}

		// 用于比较grouping函数的返回值，判断分组位于哪一个事件
		int groupingBit = (int) Math.pow(2, slicesAliases.size()) - 1;
		List<String> reversedAliases = new ArrayList<>(slicesAliases);
		Collections.reverse(reversedAliases);

		// 按漏斗顺序查询windowFunnel
		SelectBuilder lastInChainBuilder = poolBuilder.wrap("u").select(FunnelSqlConstant.USER_ID).select(dimColumns)
				.select(WindowFunnel.timestamp("toDateTime(log_time)").in(funnelWindow.toSeconds()).events(eventNames)
						.build(), WF_LEVEL)
				.select(String.format("toUInt32(log2(bitXor(%d, grouping(%s))*2))", groupingBit,
						String.join(",", reversedAliases)), FunnelSqlConstant.LEVEL_INDEX);
		for (List<String> groups : groupingSets) {
			lastInChainBuilder.groupByGroupingSets(groups.toArray(new String[0]));
		}

		// 向外套一层展开
		lastInChainBuilder = lastInChainBuilder.wrap("g1").and(WF_LEVEL + ">=" + FunnelSqlConstant.LEVEL_INDEX)
				.select(dimColumns).select("count(1)", FunnelSqlConstant.COUNT_0).groupBy(FunnelSqlConstant.LEVEL_INDEX)
				.select(FunnelSqlConstant.LEVEL_INDEX);
		for (SelectColumn dimColumn : dimColumns) {
			lastInChainBuilder.groupBy(dimColumn.toSql());
		}
		return lastInChainBuilder.build();
	}

	/**
	 * 构建人数查询
	 * 
	 * @return sql语句
	 */
	@Override
	protected String buildUV() {
		SelectBuilder poolBuilder = initEventPool();

		List<SelectColumn> dimColumns = new ArrayList<>();
		dimColumns.add(new SelectColumn(FunnelSqlConstant.DIM_DATE_ALIAS));
		dimColumns.addAll(joinUserDimensions(poolBuilder));

		List<List<String>> groupingSets = new ArrayList<>();
		// 添加汇总分组
		groupingSets.add(Arrays.asList(FunnelSqlConstant.USER_ID));
		List<String> dimGroups = new ArrayList<>();
		dimGroups.add(FunnelSqlConstant.USER_ID);
		for (SelectColumn sc : dimColumns) {
			dimGroups.add(sc.getExpression());
		}
		boolean byTrace = tryJoinTrace(poolBuilder);
		if (byTrace) {
			dimGroups.add(FunnelSqlConstant.TRACE_ID);
		}
		// 添加维度分组
		groupingSets.add(dimGroups);

		for (DimMetadata toExpose : dimensionContext.getEventDimensions()) {
			poolBuilder.select(toExpose.getAlias());
		}
		// 按漏斗顺序查询windowFunnel
		SelectBuilder lastInChainBuilder = poolBuilder.wrap("u").select(FunnelSqlConstant.USER_ID).select(dimColumns);
		for (List<String> groups : groupingSets) {
			lastInChainBuilder.groupByGroupingSets(groups.toArray(new String[0]));
		}

		Map<String, String> pairMap = new HashMap<>();
		for (DimCondition condition : dimConditions) {
			String dimKey = "dim" + condition.getIndex(), dimIndex = "level" + condition.getIndex();
			// 为每组条件生成一个windowFunnel
			lastInChainBuilder.select("'" + condition.getIndex() + "'", dimKey)
					.select(WindowFunnel.timestamp("toDateTime(log_time)").in(funnelWindow.toSeconds())
							.events(eventNames).conditions(condition.getConditionMap()).build(), dimIndex);
			pairMap.put(dimKey, dimIndex);
		}
		StringBuilder ajBuilder = new StringBuilder("arrayJoin([(");
		ajBuilder.append(pairMap.entrySet().stream().map(p -> p.getKey() + "," + p.getValue())
				.collect(Collectors.joining("),(")));
		ajBuilder.append(")])");
		lastInChainBuilder = lastInChainBuilder.wrap("aj", new SelectColumn(ajBuilder.toString(), "transformed"))
				.select(dimColumns);

		// 向外套一层展开
		lastInChainBuilder = lastInChainBuilder.wrap("g0").select("transformed.1", FunnelSqlConstant.BY_FIELD_ALIAS)
				.select("arrayWithConstant(CAST(ifNull(transformed.2, 0), 'Int32'), 1)", "levels")
				.select("arrayJoin(arrayEnumerate(levels))", FunnelSqlConstant.LEVEL_INDEX).select(dimColumns);

		if (byTrace) {
			// 统计人数情况下，如有关联属性，除关联属性外再次分组取最深转化
			lastInChainBuilder = lastInChainBuilder.wrapExcept("g1", Arrays.asList(WF_LEVEL))
					.select("max(" + WF_LEVEL + ")", WF_LEVEL);
			for (String dimGroup : dimGroups) {
				if (!FunnelSqlConstant.TRACE_ID.equals(dimGroup)) {
					lastInChainBuilder.groupBy(dimGroup);
				}
			}
		}

		// 分组统计
		lastInChainBuilder = lastInChainBuilder.wrap("g2").select("count(1)", FunnelSqlConstant.COUNT_0)
				.groupBy(FunnelSqlConstant.LEVEL_INDEX).select(FunnelSqlConstant.LEVEL_INDEX)
				.groupBy(FunnelSqlConstant.BY_FIELD_ALIAS).select(FunnelSqlConstant.BY_FIELD_ALIAS);
		for (SelectColumn dimColumn : dimColumns) {
			lastInChainBuilder.groupBy(dimColumn.getExpression()).select(dimColumn.getExpression());
		}
		return lastInChainBuilder.build();
	}

}
