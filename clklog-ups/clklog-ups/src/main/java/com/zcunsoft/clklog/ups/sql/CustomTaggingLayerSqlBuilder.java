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

package com.zcunsoft.clklog.ups.sql;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.builder.ConditionSqlBuilder;
import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.SequenceSqlBuilder;
import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.NumberAttrFuncType;
import com.zcunsoft.clklog.sql.enums.RelationType;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.models.Filter;
import com.zcunsoft.clklog.sql.models.MeasureCondition;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.sql.utils.SqlFragments;
import com.zcunsoft.clklog.ups.models.rules.CustomTaggingLayer;
import com.zcunsoft.clklog.ups.models.rules.MeasureFilter;
import com.zcunsoft.clklog.ups.models.rules.SequenceFilter;

/**
 * 自定义标签层sql构建者
 * 
 * @author cheng
 *
 */
public class CustomTaggingLayerSqlBuilder {

	/**
	 * 以用户分层定义初始化
	 *
	 * @param funnelLayer 单层分层查询模型
	 * @param layerIndex  分层索引
	 * @return builder
	 */
	public static CustomTaggingLayerSqlBuilder from(CustomTaggingLayer funnelLayer, int layerIndex) {
		return new CustomTaggingLayerSqlBuilder(funnelLayer, layerIndex);
	}

	private final CustomTaggingLayer groupingLayer;

	private final Integer layerIndex;

	private CustomTaggingLayerSqlBuilder(CustomTaggingLayer groupingLayer, int layerIndex) {
		if (Objects.isNull(groupingLayer.getRules())) {
			throw new RuntimeException("标签描述无效");
		}
		this.groupingLayer = groupingLayer;
		this.layerIndex = layerIndex;
	}

	/**
	 * 组装sql
	 * 
	 * @return 标签sql
	 */
	public String build() {
		RelationType relation = RelationType.parse(groupingLayer.getRelation());
		if (relation == null) {
			throw new IllegalArgumentException("子筛选关系无效");
		}
		List<String> collections = new ArrayList<>();
		String attributeSql = buildAttributeFilter(groupingLayer.getRules().getAttribute());
		if (StringUtils.hasLength(attributeSql)) {
			collections.add(attributeSql);
		}
		String behaviorSql = buildBehaviorFilter(groupingLayer.getRules().getBehavior());
		if (StringUtils.hasLength(behaviorSql)) {
			collections.add(new DbCollection(behaviorSql).toSql());
		}
		String sequenceSql = buildSequenceFilter(groupingLayer.getRules().getSequence());
		if (StringUtils.hasLength(sequenceSql)) {
			collections.add(new DbCollection(sequenceSql).toSql());
		}
		if (collections.size() == 0) {
			throw new IllegalArgumentException("标签描述无效");
		}
		return SelectBuilder
				.from(new DbCollection(collections.stream()
						.collect(Collectors.joining(
								RelationType.OR.equals(relation) ? SqlFragments.UNION_ALL : SqlFragments.INTERSECT))))
				.select("DISTINCT user_id").select(layerIndex + "", "val").build();
	}

	/**
	 * 组装用户属性过滤sql
	 * 
	 * @return
	 */
	private String buildAttributeFilter(Filter attributeFilter) {
		String sql = null;
		// 组装属性过滤
		if (Objects.nonNull(attributeFilter) && !CollectionUtils.isEmpty(attributeFilter.getFilters())) {
			sql = SelectBuilder.from(new Table(EventStorage.PLACEHOLDER_LOG_USER, SqlConsts.TB_LOG_USER))
					.select(SqlConsts.COL_USER_ID).and("project_name = :projectName").and(attributeFilter).build();
		}
		return sql;
	}

	/**
	 * 组装用户行为过滤sql
	 * 
	 * @return
	 */
	private String buildBehaviorFilter(MeasureFilter measureFilter) {
		String sql = null;
		if (Objects.nonNull(measureFilter) && !CollectionUtils.isEmpty(measureFilter.getMeasures())) {
			List<String> collectionSqls = new ArrayList<>();
			for (int i = 0; i < measureFilter.getMeasures().size(); i++) {
				MeasureCondition condition = measureFilter.getMeasures().get(i);
				String measureAlias = "ag" + i;
				String aggregatedSql = AggregatorBuilder.from(condition.getEventName())
						.withProperty(condition.getFieldType(), condition.getField()).filter(condition.getFilter())
						.apply(condition.getAggregator()).between(condition.getEarlistTime(), condition.getLatestTime())
						.build(measureAlias);
				String conditionSql = "";
				// TODO: 重构
				if (NumberAttrFuncType.equal.getValue().equalsIgnoreCase(condition.getFunction())) {
					conditionSql = measureAlias + " in " + ConditionSqlBuilder.buildInFuncValues(condition.getParams());
				} else if (NumberAttrFuncType.notEqual.getValue().equalsIgnoreCase(condition.getFunction())) {
					conditionSql = measureAlias + " not in "
							+ ConditionSqlBuilder.buildInFuncValues(condition.getParams());
				} else if (NumberAttrFuncType.greater.getValue().equalsIgnoreCase(condition.getFunction())) {
					conditionSql = measureAlias + " > '" + condition.getParams().get(0) + "'";
				} else if (NumberAttrFuncType.less.getValue().equalsIgnoreCase(condition.getFunction())) {
					conditionSql = measureAlias + " < '" + condition.getParams().get(0) + "'";
				} else if (NumberAttrFuncType.isSet.getValue().equalsIgnoreCase(condition.getFunction())) {
					conditionSql = measureAlias + " > 0";
				} else if (NumberAttrFuncType.notSet.getValue().equalsIgnoreCase(condition.getFunction())) {
					conditionSql = measureAlias + " = 0";
				} else if (NumberAttrFuncType.between.getValue().equalsIgnoreCase(condition.getFunction())) {
					conditionSql = measureAlias + " >= '" + condition.getParams().get(0) + "' and " + measureAlias
							+ " <= '" + condition.getParams().get(1) + "'";
				}

				collectionSqls.add(SelectBuilder.from(new DbCollection(aggregatedSql)).and(conditionSql)
						.select(SqlConsts.COL_USER_ID).build());
			}
			RelationType relation = RelationType.parse(measureFilter.getRelation());
			if (relation == null) {
				throw new IllegalArgumentException("用户行为子筛选关系无效");
			}
			sql = collectionSqls.stream().collect(Collectors
					.joining(RelationType.OR.equals(relation) ? SqlFragments.UNION_ALL : SqlFragments.INTERSECT));
		}
		return sql;
	}

	/**
	 * 组装用户行为序列sql
	 * 
	 * @return
	 */
	private String buildSequenceFilter(SequenceFilter sequenceFilter) {
		String sql = null;
		if (Objects.nonNull(sequenceFilter) && !CollectionUtils.isEmpty(sequenceFilter.getSequences())) {
			List<String> collectionSqls = new ArrayList<>();
			for (int i = 0; i < sequenceFilter.getSequences().size(); i++) {
				collectionSqls.add(SequenceSqlBuilder.from(sequenceFilter.getSequences().get(i)).build());
			}
			RelationType relation = RelationType.parse(sequenceFilter.getRelation());
			if (relation == null) {
				throw new IllegalArgumentException("用户行为子筛选关系无效");
			}
			sql = collectionSqls.stream().collect(Collectors
					.joining(RelationType.OR.equals(relation) ? SqlFragments.UNION_ALL : SqlFragments.INTERSECT));
		}
		return sql;
	}

}
