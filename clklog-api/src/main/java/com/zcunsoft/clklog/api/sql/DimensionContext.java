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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import com.zcunsoft.clklog.api.models.eventanalysis.FunnelAnalysis;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelLayer;
import com.zcunsoft.clklog.api.sql.model.DimCondition;
import com.zcunsoft.clklog.api.sql.model.DimMetadata;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.sql.builder.JoinBuilder;
import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.builder.models.JoinCondition;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.FieldType;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.models.ByField;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 维度上下文
 * 
 * @author cheng
 *
 */
public class DimensionContext {

	private final Map<Integer, List<DimMetadata>> eventDimMap;

	private final DimMetadata[] eventDims;

	private final DimMetadata[] userDims;

	/**
	 * 构造器
	 * <p>
	 * 根据漏斗查询模型构建维度上下文
	 * 
	 * @param funnelAnalysis 漏斗查询模型
	 */
	public DimensionContext(FunnelAnalysis funnelAnalysis) {
		this.eventDimMap = initDimMap(funnelAnalysis);
		userDims = eventDimMap.containsKey(0) ? eventDimMap.get(0).toArray(new DimMetadata[0]) : new DimMetadata[0];
		eventDims = eventDimMap.entrySet().stream().filter(es -> es.getKey() > 0).flatMap(es -> es.getValue().stream())
				.toArray(DimMetadata[]::new);
	}

	/**
	 * 组装维度条件列表
	 * 
	 * @param rows 维度返回行
	 * @return
	 */
	public List<DimCondition> box(List<Map<String, Object>> rows) {
		assert rows != null;
		if (rows.size() == 0) {
			return new ArrayList<>();
		}

		List<DimCondition> ret = new ArrayList<>();
		IntStream.range(0, rows.size()).forEach(i -> {
			DimCondition dc = box(rows.get(i), i + 1);
			if (dc != null) {
				ret.add(dc);
			}
		});
		return ret;
	}

	/**
	 * 组装单行维度条件
	 * 
	 * @param row
	 * @return
	 */
	private DimCondition box(Map<String, Object> row, int index) {
		DimCondition ret = new DimCondition(index);
		Map<String, String> conditionMap = ret.getConditionMap();
		for (DimMetadata dim : eventDims) {
			if (!row.containsKey(dim.getAlias())) {
				return null;
			}
			String paramKey = dim.getAlias() + "@" + index;
			String cond = dim.getAlias() + "=:" + paramKey;
			if (!conditionMap.containsKey(dim.getEventName())) {
				conditionMap.put(dim.getEventName(), cond);
			} else {
				conditionMap.put(dim.getEventName(), conditionMap.get(dim.getEventName()) + SqlFragments.AND + cond);
			}
			ret.getParamMap().put(paramKey, row.get(dim.getAlias()));
		}
		return ret;
	}

	/**
	 * 组装维度查询
	 * 
	 * @param after  起始时间
	 * @param before 结束时间
	 * @return 查询构建器
	 */
	public SelectBuilder combinationQuery() {
		if (eventDimMap.size() == 0) {
			return null;
		}
		int limit = 1;
		List<SelectBuilder> dimSelects = new ArrayList<>();
		List<SelectColumn> combineDims = new ArrayList<>();
		for (Entry<Integer, List<DimMetadata>> pair : eventDimMap.entrySet()) {
			limit = 1;
			if (pair.getKey() == 0 || pair.getValue().size() == 0) {
				continue;
			}
			List<DimMetadata> dims = pair.getValue();
			String eventName = dims.get(0).getEventName();
			SelectBuilder sb = SelectBuilder.from(new Table(EventStorage.PLACEHOLDER_LOG_EVENT, SqlConsts.TB_LOG_EVENT))
					.and("event_name='" + eventName + "'").and("stat_date >= :afterDate")
					.and("stat_date <= :beforeDate");
			for (DimMetadata dim : dims) {
//					TODO: 带入参数类型
				String expression = EventStorage.eventProperty(dim.getPropertyName(), "String");
				sb.groupBy(expression).select(expression, dim.getAlias());
				combineDims.add(new SelectColumn(dim.getAlias()));
				limit *= 100;
			}
			sb = sb.select("count(1)", FunnelSqlConstant.COUNT_0).wrapAll("d0").orderByDesc(FunnelSqlConstant.COUNT_0)
					.limit(limit);
			dimSelects.add(sb);

		}
		if (dimSelects.size() > 1) {
			DbCollection master = new DbCollection(dimSelects.get(0).build(), "c0");
			SelectBuilder cjsb = SelectBuilder.from(master);
			for (int i = 1; i < dimSelects.size(); i++) {
				DbCollection right = new DbCollection(dimSelects.get(i).build(), "c" + i);
				cjsb.join(JoinBuilder.from(master).crossJoin(right).build());
			}
			return cjsb.select(combineDims);
		} else {
			return dimSelects.get(0);
		}
	}

	/**
	 * 组装事件维度查询
	 * 
	 * @return 各层的维度查询
	 */
	public List<SelectBuilder> eventDimLayers() {
		if (eventDimMap.size() == 0) {
			return new ArrayList<>();
		}
		List<SelectBuilder> dimSelects = new ArrayList<>();
		for (Integer layerIndex : eventDimMap.keySet()) {
			List<DimMetadata> dims = eventDimMap.get(layerIndex);
			if (layerIndex > 0) {
				// 事件属性
				String eventName = dims.get(0).getEventName();
				SelectBuilder sb = SelectBuilder
						.from(new Table(EventStorage.PLACEHOLDER_LOG_EVENT, SqlConsts.TB_LOG_EVENT))
						.and("project_name = :projectName").and("event_name='" + eventName + "'")
						.and("stat_date >= :afterDate").and("stat_date <= :beforeDate").groupBy(SqlConsts.COL_USER_ID)
						.select(SqlConsts.COL_USER_ID).select("'" + eventName + "'", "event_name");
				for (DimMetadata dim : dims) {
					// TODO: 带入参数类型
					// TODO: 是否需要排序？
					sb.select(String.format("groupArrayDistinct(100)(%s)",
							EventStorage.eventProperty(dim.getPropertyName(), "String")), dim.getAlias());
				}
				dimSelects.add(sb);
			}
		}
		return dimSelects;
	}

	/**
	 * 获取事件维度
	 * 
	 * @return
	 */
	public DimMetadata[] getEventDimensions() {
		return eventDims;
	}

	/**
	 * 获取用户维度
	 * 
	 * @return
	 */
	public DimMetadata[] getUserDimensions() {
		return userDims;
	}

	/**
	 * 获取维度值列表
	 * <p>
	 * 安全方法，特别处理单维度值的场景
	 * 
	 * @param row
	 * @return
	 */
	@SuppressWarnings("unchecked")
	private List<Object> getDimValuesSafe(Map<String, Object> row) {
		assert row != null && row.containsKey(FunnelSqlConstant.DIM_COMBINATION);
		Object val = row.get(FunnelSqlConstant.DIM_COMBINATION);
		if (val == null) {
			return null;
		} else if (!List.class.isAssignableFrom(val.getClass())) {
			return Arrays.asList(val);
		} else {
			return (List<Object>) val;
		}
	}

	private Map<Integer, List<DimMetadata>> initDimMap(FunnelAnalysis funnelAnalysis) {
		Map<String, Integer> reverseMap = new HashMap<>();
		int index = 1;
		for (FunnelLayer step : funnelAnalysis.getSteps()) {
			reverseMap.put(step.getEventName(), index++);
		}
		index = 1;
		Map<Integer, List<DimMetadata>> dimMap = new HashMap<>();
		for (ByField bf : funnelAnalysis.getByFields()) {
			int layerIndex = 0; // 非事件属性设层数0
			if (FieldType.Event.getValue().equals(bf.getFieldType())) {
				// 处理用户属性
				if (!reverseMap.containsKey(bf.getEventName())) {
					// 未找到匹配事件跳过
					continue;
				}
				layerIndex = reverseMap.get(bf.getEventName());
			}
			List<DimMetadata> eventDims;
			if (!dimMap.containsKey(layerIndex)) {
				eventDims = new ArrayList<>();
			} else {
				eventDims = dimMap.get(layerIndex);
			}
			eventDims.add(new DimMetadata(bf, layerIndex, index++));
			dimMap.put(layerIndex, eventDims);
		}
		return dimMap;
	}

	/**
	 * 是否为空
	 * 
	 * @return
	 */
	public boolean isEmpty() {
		return eventDimMap.isEmpty();
	}

}
