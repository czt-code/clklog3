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
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.api.models.eventanalysis.FunnelAnalysis;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelLayer;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelWindow;
import com.zcunsoft.clklog.api.sql.model.ClassifiedFilter;
import com.zcunsoft.clklog.api.sql.model.DimCondition;
import com.zcunsoft.clklog.api.sql.model.DimMetadata;
import com.zcunsoft.clklog.api.sql.model.FunnelMeasurement;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.sql.builder.JoinBuilder;
import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.WindowFunnel;
import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.builder.models.JoinCondition;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.RelationType;
import com.zcunsoft.clklog.sql.models.Filter;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 使用clickhouse windowFunnel函数的实现
 * 
 * @author cheng
 *
 */
public class WindowFunnelSqlBuilder implements FunnelSqlBuilder {

	protected static final String EVENT_POOL_ALIAS = "u0";

	/**
	 * window funnel返回值别名
	 */
	protected static final String WF_LEVEL = "level";

	/**
	 * 限制返回行数
	 */
	public static final int RESULT_LIMIT = 10000;

	protected FunnelWindow funnelWindow;

	protected final FunnelAnalysis funnelAnalysis;
	protected final String[] eventNames;
	/**
	 * 全局过滤条件
	 */
	protected final ClassifiedFilter classifiedFilter;
	/**
	 * 维度上下文
	 */
	protected final DimensionContext dimensionContext;
	/**
	 * 维度值集合（分次查询用）
	 */
	protected List<DimCondition> dimConditions;

	/**
	 * 构造器
	 * 
	 * @param funnelAnalysis 漏斗查询模型
	 */
	public WindowFunnelSqlBuilder(FunnelAnalysis funnelAnalysis) {
		this.funnelAnalysis = funnelAnalysis;
		this.funnelWindow = funnelAnalysis.getWindow();
		this.dimensionContext = new DimensionContext(funnelAnalysis);
		this.eventNames = funnelAnalysis.getSteps().stream().map(s -> s.getEventName()).toArray(String[]::new);
		if (funnelAnalysis.getFilter() != null) {
			classifiedFilter = FunnelExpressionVisitor.classifyGlobalFilter(funnelAnalysis.getFilter());
		} else {
			classifiedFilter = new ClassifiedFilter();
		}
	}

	/**
	 * 构造查询语句
	 */
	public String build() {
		assert funnelAnalysis != null && getDimensionContext() != null;
		if (FunnelMeasurement.UV.equals(funnelAnalysis.getMeasurement())) {
			return buildUV();
		} else {
			return buildPV();
		}
	}

	/**
	 * 构建人次查询
	 * 
	 * @return sql语句
	 */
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
		return lastInChainBuilder.limit(RESULT_LIMIT).build();
	}

	/**
	 * 构建人数查询
	 * 
	 * @return sql语句
	 */
	protected String buildUV() {
		SelectBuilder poolBuilder = initEventPool();

		List<SelectColumn> dimColumns = new ArrayList<>();
		dimColumns.add(new SelectColumn(FunnelSqlConstant.DIM_DATE_ALIAS));
		dimColumns.addAll(joinEventDimensions(poolBuilder));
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

		// 按漏斗顺序查询windowFunnel
		SelectBuilder lastInChainBuilder = poolBuilder.wrap("u").select(FunnelSqlConstant.USER_ID).select(dimColumns)
				.select(WindowFunnel.timestamp("toDateTime(log_time)").in(funnelWindow.toSeconds()).events(eventNames)
						.build(), WF_LEVEL);
		for (List<String> groups : groupingSets) {
			lastInChainBuilder.groupByGroupingSets(groups.toArray(new String[0]));
		}

		if (byTrace) {
			// 统计人数情况下，如有关联属性，除关联属性外再次分组取最深转化
			lastInChainBuilder = lastInChainBuilder.wrapExcept("g0", Arrays.asList(WF_LEVEL))
					.select("max(" + WF_LEVEL + ")", WF_LEVEL);
			for (String dimGroup : dimGroups) {
				if (!FunnelSqlConstant.TRACE_ID.equals(dimGroup)) {
					lastInChainBuilder.groupBy(dimGroup);
				}
			}
		}

		// 向外套一层展开
		lastInChainBuilder = lastInChainBuilder.wrap("g1").select(dimColumns)
				.select("arrayWithConstant(CAST(ifNull(level, 0), 'Int32'), 1)", "levels")
				.select("arrayJoin(arrayEnumerate(levels))", FunnelSqlConstant.LEVEL_INDEX);

		// 分组统计
		lastInChainBuilder = lastInChainBuilder.wrap("g2").select("count(1)", FunnelSqlConstant.COUNT_0)
				.groupBy(FunnelSqlConstant.LEVEL_INDEX).select(FunnelSqlConstant.LEVEL_INDEX);
		for (SelectColumn dimColumn : dimColumns) {
			lastInChainBuilder.groupBy(dimColumn.getExpression()).select(dimColumn.getExpression());
		}
		return lastInChainBuilder.limit(RESULT_LIMIT).build();
	}

	/**
	 * 设置维度条件
	 * 
	 * @param dimConditions 维度条件
	 * @return this
	 */
	public WindowFunnelSqlBuilder conditions(List<DimCondition> dimConditions) {
		this.dimConditions = dimConditions;
		return this;
	}

	/**
	 * 构造事件数预估语句
	 * 
	 * @return 查询语句
	 */
	public String estimateTotalEvents() {
		AtomicInteger layerIndexer = new AtomicInteger(0);
		// 单独查询每层sql后union
		List<SelectBuilder> funnelLayerSelects = funnelAnalysis.getSteps().stream().map(l -> {
			WindowFunnelLayerSqlBuilder flsb = WindowFunnelLayerSqlBuilder.from(l, layerIndexer.getAndIncrement())
					.within(funnelWindow).measure(funnelAnalysis.getMeasurement())
					.byTimeSlot(funnelAnalysis.getDataType());
			if (classifiedFilter.getAndMap().containsKey(l.getEventName())) {
				// 处理对应事件过滤
				classifiedFilter.getAndMap().get(l.getEventName()).forEach(filter -> {
					flsb.filter(filter);
				});
			}
			return flsb.build();
		}).collect(Collectors.toList());

		return SelectBuilder
				.from(new DbCollection(funnelLayerSelects.stream().map(fls -> fls.build())
						.collect(Collectors.joining(SqlFragments.UNION_ALL)), EVENT_POOL_ALIAS))
				.select("count(1)", FunnelSqlConstant.COUNT_0).build();
	}

	public DimensionContext getDimensionContext() {
		return dimensionContext;
	}

	/**
	 * 创建事件池SelectBuilder
	 * 
	 * @param funnelLayerSqls 漏斗层sql
	 * @return
	 */
	protected SelectBuilder initEventPool() {
		assert funnelAnalysis != null;

		AtomicInteger layerIndexer = new AtomicInteger(0);
		// 单独查询每层sql后union
		List<SelectBuilder> funnelLayerSelects = funnelAnalysis.getSteps().stream().map(l -> {
			WindowFunnelLayerSqlBuilder flsb = WindowFunnelLayerSqlBuilder.from(l, layerIndexer.getAndIncrement())
					.within(funnelWindow).measure(funnelAnalysis.getMeasurement())
					.byTimeSlot(funnelAnalysis.getDataType());
			if (classifiedFilter.getAndMap().containsKey(l.getEventName())) {
				// 处理对应事件过滤
				classifiedFilter.getAndMap().get(l.getEventName()).forEach(filter -> {
					flsb.filter(filter);
				});
			}
			for (DimMetadata dim : getDimensionContext().getEventDimensions()) {
				if (dim.getEventName().equals(l.getEventName())) {
					flsb.byProperty(dim.getPropertyName(), dim.getAlias());
				} else {
					flsb.MockProperty(dim.getAlias());
				}
			}
			return flsb.build();
		}).collect(Collectors.toList());

		return SelectBuilder
				.from(new DbCollection(funnelLayerSelects.stream().map(fls -> fls.build())
						.collect(Collectors.joining(SqlFragments.UNION_ALL)), EVENT_POOL_ALIAS))
				.select("log_time").select(EVENT_POOL_ALIAS + ".event_name", "event_name")
				.select(FunnelSqlConstant.DIM_DATE_ALIAS)
				.select(EVENT_POOL_ALIAS + "." + FunnelSqlConstant.USER_ID, FunnelSqlConstant.USER_ID);
	}

	/**
	 * join事件维度
	 * 
	 * @param poolBuilder 事件池Builder
	 */
	protected List<SelectColumn> joinEventDimensions(SelectBuilder poolBuilder) {
		final List<SelectColumn> dimAliases = new ArrayList<>();
		if (getDimensionContext().getEventDimensions().length >= 0) {
			AtomicInteger layerIndexer = new AtomicInteger(1);
			for (SelectBuilder dimLayer : getDimensionContext().eventDimLayers()) {
				String layerAlias = "d" + layerIndexer.getAndIncrement();
				poolBuilder.join(JoinBuilder.from(EVENT_POOL_ALIAS)
						.leftJoin(new DbCollection(dimLayer.build(), layerAlias))
						.on(JoinCondition.equals(EVENT_POOL_ALIAS + ".user_id", layerAlias + ".user_id")).build());
				dimLayer.getSelects().stream().filter(s -> s.getAlias() != null && s.getAlias().startsWith("dim_"))
						.forEach(s -> {
							poolBuilder.select(String.format(
									"if(%1$s.event_name = %2$s.event_name, %1$s.%3$s, arrayJoin(%2$s.`%3$s`))",
									EVENT_POOL_ALIAS, layerAlias, s.getAlias()), s.getAlias());
							dimAliases.add(new SelectColumn(s.getAlias()));
						});
			}
		}
		return dimAliases;
	}

	/**
	 * join用户维度
	 * 
	 * @param poolBuilder 事件池Builder
	 */
	protected List<SelectColumn> joinUserDimensions(SelectBuilder poolBuilder) {
		DimMetadata[] dims = getDimensionContext().getUserDimensions();
		final List<SelectColumn> dimAliases = new ArrayList<>();
		// 如果存在用户维度或是有全局用户过滤条件，需要join用户表
		boolean filter = classifiedFilter.getAndMap().containsKey("");
		if (dims.length > 0 || filter) {
			String layerAlias = "d0";
			poolBuilder.join(JoinBuilder.from(EVENT_POOL_ALIAS)
					.leftJoin(new Table(EventStorage.PLACEHOLDER_LOG_USER, layerAlias))
					.on(JoinCondition.equals(EVENT_POOL_ALIAS + ".user_id", layerAlias + ".user_id")).build());
			for (DimMetadata dim : dims) {
				poolBuilder.select(EventStorage.userProperty(dim.getPropertyName(), "String", layerAlias),
						dim.getAlias());
				dimAliases.add(new SelectColumn(dim.getAlias()));
			}
			if (filter) {
				Filter gf = new Filter();
				gf.setFilters(classifiedFilter.getAndMap().get(""));
				gf.setRelation(RelationType.AND.getValue());
				gf.getFilters().stream().flatMap(bf -> bf.getConditions().stream()).forEach(c -> {
					c.setCollectionAlias(layerAlias);
				});
				poolBuilder.and(gf);
			}
		}
		return dimAliases;
	}

	/**
	 * 对每一层漏斗事件切分会话并查询返回
	 * 
	 * @param poolBuilder   事件池Builder
	 * @param slicesAliases 切片列别名列表
	 * @return 事件池Builder
	 */
	protected SelectBuilder sliceByEvent(SelectBuilder poolBuilder, List<String> slicesAliases) {
		assert poolBuilder != null && slicesAliases != null;
		for (DimMetadata dimMeta : dimensionContext.getEventDimensions()) {
			poolBuilder.select(dimMeta.getAlias());
		}
		poolBuilder = poolBuilder
				// 按用户分组，log_time升序排序，查询上一个事件名，别名为last_event
				.select("lagInFrame(event_name, 1) OVER (partition by user_id ORDER BY log_time)", "last_event")
				.wrapAll(EVENT_POOL_ALIAS);
		// 自第二层事件起，对每层事件e，当第n-1个事件为e而第n个事件不为e时，切分一个e的会话
		for (int i = 0; i < funnelAnalysis.getSteps().size(); i++) {
			String slicesAlias = "slices_" + (i + 1);
			slicesAliases.add(slicesAlias);
			if (i == 0) {
				poolBuilder.select(String.format(
						"sumIf(1, event_name='%s') OVER (partition by user_id ORDER BY log_time ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW)",
						funnelAnalysis.getSteps().get(i).getEventName()), slicesAlias);
			} else {
				poolBuilder.select(String.format(
						"sumIf(1, last_event='%s' and event_name<>last_event) OVER (partition by user_id ORDER BY log_time ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW)",
						funnelAnalysis.getSteps().get(i).getEventName()), slicesAlias);
			}
		}
		return poolBuilder;
	}

	/**
	 * join关联属性表
	 * 
	 * @param poolBuilder 事件池Builder
	 * @return 是否带关联属性
	 */
	protected boolean tryJoinTrace(SelectBuilder poolBuilder) {
		// 关联属性计数
		FunnelLayer[] relevantLayers = funnelAnalysis.getSteps().stream()
				.filter(s -> StringUtils.hasLength(s.getRelevanceField())).toArray(FunnelLayer[]::new);
		if (relevantLayers.length <= 1) {
			// 少于一个关联属性不起效
			return false;
		}
		if (relevantLayers.length < funnelAnalysis.getSteps().size()) {
			// 关联层数小于总层数时，事件池join首层的trace id, arrayJoin展开无trace id的层
			poolBuilder
					.with(WindowFunnelLayerSqlBuilder.from(relevantLayers[0], 0).threadSet().build(),
							FunnelSqlConstant.TRACE_ALIAS)
					.join(JoinBuilder.from(EVENT_POOL_ALIAS).leftJoin(FunnelSqlConstant.TRACE_ALIAS)
							.on(JoinCondition.equals(EVENT_POOL_ALIAS + ".user_id",
									FunnelSqlConstant.TRACE_ALIAS + ".user_id"))
							.build())
					.select(String.format("if(%1$s is null, arrayJoin(arrayConcat(%2$s.`%3$s`,[''])), %1$s)",
							FunnelSqlConstant.TRACE_ID, FunnelSqlConstant.TRACE_ALIAS, FunnelSqlConstant.TRACE_SET),
							FunnelSqlConstant.TRACE_ID);
		} else {
			// 关联层数等于总层数时，直接返回traceId
			poolBuilder.select(FunnelSqlConstant.TRACE_ID);
		}
		return true;
	}

}
