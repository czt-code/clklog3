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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;

import com.zcunsoft.clklog.api.models.eventanalysis.FunnelAnalysis;
import com.zcunsoft.clklog.api.sql.model.FunnelLayerSql;
import com.zcunsoft.clklog.api.sql.model.FunnelSql;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.sql.builder.JoinBuilder;
import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.builder.models.JoinCondition;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.models.ByField;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 漏斗层sql构建器
 */
@Deprecated
public class FunnelSqlBuilder {

	private final FunnelAnalysis funnelAnalysis;
	private final Map<String, List<ByField>> byFieldsMap;
	private final Map<String, List<ByField>> globalFiltersMap;

	/**
	 * 构造器
	 * 
	 * @param funnelAnalysis 漏斗查询模型
	 */
	private FunnelSqlBuilder(FunnelAnalysis funnelAnalysis) {
		this.funnelAnalysis = funnelAnalysis;
		byFieldsMap = CollectionUtils.isEmpty(funnelAnalysis.getByFields()) ? new HashMap<>()
				: funnelAnalysis.getByFields().stream().collect(Collectors.groupingBy(ep -> ep.getEventName()));
		if (Objects.nonNull(funnelAnalysis.getFilter())) {
			globalFiltersMap = funnelAnalysis.getFilter().getFilters().stream().flatMap(f -> f.getConditions().stream())
					.map(p -> p.getProperty()).collect(Collectors.groupingBy(ep -> ep.getEventName()));
		} else {
			globalFiltersMap = new HashMap<>();
		}
	}

	/**
	 * 初始化builder
	 * 
	 * @param funnelAnalysis 漏斗查询模型
	 * @return builder示例
	 */
	public static FunnelSqlBuilder from(FunnelAnalysis funnelAnalysis) {
		return new FunnelSqlBuilder(funnelAnalysis);
	}

	/**
	 * 构造方法
	 * 
	 * @return 漏斗层sql
	 */
	public FunnelSql build() {
		AtomicInteger byFieldIndexer = new AtomicInteger(0);
		AtomicInteger layerIndexer = new AtomicInteger(0);
		AtomicInteger filterIndexer = new AtomicInteger(0);
		List<FunnelLayerSql> funnelLayerSqls = funnelAnalysis.getSteps().stream().map(l -> {
			FunnelLayerSqlBuilder flsb = FunnelLayerSqlBuilder.from(l, layerIndexer.getAndIncrement())
					.withIn(funnelAnalysis.getWindow()).measure(funnelAnalysis.getMeasurement());
			if (byFieldsMap.containsKey(l.getEventName())) {
				for (ByField byField : byFieldsMap.get(l.getEventName())) {
					flsb.byProperty(byField.getPropertyName(), byField.getFieldType(),
							FunnelSqlConstant.BY_FIELD_ALIAS + byFieldIndexer.getAndIncrement());
				}
			}
			if (globalFiltersMap.containsKey(l.getEventName())) {
				for (ByField byField : globalFiltersMap.get(l.getEventName())) {
					String extractAlias = FunnelSqlConstant.FILTER_FIELD_ALIAS + filterIndexer.getAndIncrement();
					flsb.extract(byField.getPropertyName(), byField.getFieldType(), extractAlias);
					byField.setAlias(extractAlias);
				}
			}
			return flsb.build();
		}).collect(Collectors.toList());

		FunnelUserSqlBuilder flub = FunnelUserSqlBuilder.withAlias(FunnelSqlConstant.LOG_USER_ALIAS);
		// 处理用户分组属性
		if (byFieldsMap.containsKey(FunnelSqlConstant.EMPTY_STRING)) {
			for (ByField byField : byFieldsMap.get(FunnelSqlConstant.EMPTY_STRING)) {
				flub.byProperty(byField.getPropertyName(), byField.getFieldType(),
						FunnelSqlConstant.BY_FIELD_ALIAS + byFieldIndexer.getAndIncrement());
			}
		}
		// 处理用户过滤条件
		if (globalFiltersMap.containsKey(FunnelSqlConstant.EMPTY_STRING)) {
			for (ByField byField : globalFiltersMap.get(FunnelSqlConstant.EMPTY_STRING)) {
				String extractAlias = FunnelSqlConstant.FILTER_FIELD_ALIAS + filterIndexer.getAndIncrement();
				flub.extract(byField.getPropertyName(), byField.getFieldType(), extractAlias);
				byField.setAlias(extractAlias);
			}
		}
		if (flub.isValid()) {
			funnelLayerSqls.add(flub.build());
		}

		FunnelSql funnelSql = new FunnelSql();
		funnelSql.setCollectionSql(chainJoin(funnelLayerSqls));
		funnelSql.setAlias(FunnelSqlConstant.FUNNEL_ALIAS);
		funnelSql.setMeasureColumns(funnelLayerSqls.stream().filter(c -> Objects.nonNull(c.getMeasureColumn()))
				.map(c -> c.getMeasureColumn()).toArray(SelectColumn[]::new));
		funnelSql.setGroupingColumns(
				funnelLayerSqls.stream().flatMap(c -> Arrays.stream(c.getGroupColumns())).toArray(SelectColumn[]::new));
		funnelSql.setFilter(funnelAnalysis.getFilter());
		return funnelSql;
	}

	/**
	 * 串联join每层漏斗
	 * 
	 * @param funnelLayerSqls 单层漏斗sql
	 * @return 多层漏斗collection sql
	 */
	private String chainJoin(List<FunnelLayerSql> funnelLayerSqls) {
		if (CollectionUtils.isEmpty(funnelLayerSqls)) {
			throw new IllegalArgumentException();
		}
		FunnelLayerSql layer0 = funnelLayerSqls.get(0);
		FunnelLayerSql lastLayer = layer0;
		JoinBuilder joinSqlBuilder = JoinBuilder.from(new DbCollection(lastLayer.getSelectSql(), lastLayer.getAlias()));
		StringBuilder columnSb = new StringBuilder(lastLayer.getMeasureColumn().getAlias());
		appendGlobalColumns(columnSb, lastLayer.getSelectColumns());
		columnSb.append(",'$ALL' AS " + FunnelSqlConstant.DIM_DATE_ALL_ALIAS);
		List<String> conditions = new ArrayList<>();
		SelectColumn relevanceColumn = lastLayer.getRelevanceColumn();

		for (int i = 1; i < funnelLayerSqls.size(); i++) {
			FunnelLayerSql currentLayer = funnelLayerSqls.get(i);
			joinSqlBuilder.leftJoin(new DbCollection(currentLayer.getSelectSql(), currentLayer.getAlias()))
					.on(JoinCondition.equals(
							SqlFragments.column(layer0.getSelectColumns()[0].getAlias(), layer0.getAlias()),
							SqlFragments.column(currentLayer.getSelectColumns()[0].getAlias(),
									currentLayer.getAlias())));
			if (Objects.nonNull(currentLayer.getRelevanceColumn())) {
				if (Objects.nonNull(relevanceColumn)) {
					joinSqlBuilder.on(JoinCondition.equals(relevanceColumn.getAlias(),
							currentLayer.getRelevanceColumn().getAlias()));
				}
				relevanceColumn = currentLayer.getRelevanceColumn();
			}

			if (Objects.nonNull(currentLayer.getMeasureColumn())) {
				conditions.add(
						String.format("%s.%s > %s.%s", currentLayer.getAlias(), "log_time_" + currentLayer.getAlias(),
								lastLayer.getAlias(), "log_time_" + lastLayer.getAlias()));
				columnSb.append(",");
				columnSb.append(String.format("If(%1$s, %2$s, null) AS %2$s",
						String.join(SqlFragments.AND, conditions) + SqlFragments.AND
								+ String.format("l0.log_limit_l0 >= %s.%s", currentLayer.getAlias(),
										"log_time_" + currentLayer.getAlias()),
						currentLayer.getMeasureColumn().getAlias()));
			}
			appendGlobalColumns(columnSb, currentLayer.getSelectColumns());
			lastLayer = currentLayer;
		}

		return String.format("SELECT %s FROM %s", columnSb.toString(), joinSqlBuilder.build());
	}

	/**
	 * 拼接全局select字段
	 * 
	 * @param sb      stringbuilder
	 * @param columns select字段集合
	 */
	private void appendGlobalColumns(StringBuilder sb, SelectColumn... columns) {
		if (columns != null && columns.length > 0) {
			for (SelectColumn column : columns) {
				if (column.isGlobal()) {
					sb.append(",");
					sb.append(column.getAlias());
				}
			}
		}
	}

}
