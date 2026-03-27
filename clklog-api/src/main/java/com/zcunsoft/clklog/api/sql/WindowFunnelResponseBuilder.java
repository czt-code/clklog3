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

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.time.temporal.IsoFields;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.clickhouse.data.value.UnsignedInteger;
import com.clickhouse.data.value.UnsignedLong;
import com.zcunsoft.clklog.api.models.eventanalysis.FlatFunnelResponse;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelAnalysis;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelRow;
import com.zcunsoft.clklog.api.sql.model.DimCondition;
import com.zcunsoft.clklog.api.sql.model.DimMetadata;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.sql.enums.DimensionType;

/**
 * 漏斗返回模型构建器
 */
public class WindowFunnelResponseBuilder {

	private static final String ALL = "$ALL";
	private static final String VALUES_SPLITTER = "..";
	private static final Pattern YEAR_WEEK_PATTERN = Pattern.compile("(\\d{4})-(\\d{2})");

	/**
	 * 初始化builder
	 *
	 * @param funnelAnalysis 漏斗查询模型
	 * @return builder示例
	 */
	public static WindowFunnelResponseBuilder from(FunnelAnalysis funnelAnalysis) {
		return new WindowFunnelResponseBuilder(funnelAnalysis);
	}

	/**
	 * 周日期转化
	 * 
	 * @param datetimeYV
	 * @param after
	 * @param before
	 * @return
	 */
	private static String toFriendlyString(String datetimeYV, LocalDate after, LocalDate before) {
		Matcher match = YEAR_WEEK_PATTERN.matcher(datetimeYV);
		if (!match.matches()) {
			return datetimeYV;
		}
		int year = Integer.valueOf(match.group(1));
		int weekNumber = Integer.valueOf(match.group(2));
		LocalDate monday = LocalDate.of(year, 1, 1).with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, weekNumber)
				.with(ChronoField.DAY_OF_WEEK, DayOfWeek.MONDAY.getValue());
		LocalDate sunday = LocalDate.of(year, 1, 1).with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, weekNumber)
				.with(ChronoField.DAY_OF_WEEK, DayOfWeek.SUNDAY.getValue());
		return String.format("%s~%s", (after.isBefore(monday) ? monday : after).toString(),
				(before.isAfter(sunday) ? sunday : before).toString());
	}

	/**
	 * 维度列名
	 */
	private String[] dimAliases = new String[0];

	private final FunnelAnalysis request;
	private final FlatFunnelResponse funnelResponse;

	/**
	 * 时间/维度组合字典
	 */
	private final Map<String, Map<String, FunnelRow>> timeDimsMap = new HashMap<>();

	private boolean partial = false;

	/**
	 * 私有构造器
	 * <p>
	 * 键为时间维度值。值为单行返回
	 * 
	 * @param funnelAnalysis 漏斗查询模型
	 */
	private WindowFunnelResponseBuilder(FunnelAnalysis funnelAnalysis) {
		this.funnelResponse = init(funnelAnalysis);
		this.request = funnelAnalysis;
		timeDimsMap.put(ALL, new HashMap<String, FunnelRow>());
	}

	/**
	 * 构建方法
	 *
	 * @return 漏斗返回模型
	 */
	public FlatFunnelResponse build() {
		List<String> timeList = new ArrayList<>();
		List<FunnelRow> rows = new ArrayList<>();
		Map<String, String[]> byValuesMap = new HashMap<>();
		timeDimsMap.keySet().stream().sorted(Comparator.comparing(String::toString)).forEach(k -> {
			timeList.add(k);
			Map<String, FunnelRow> subMap = timeDimsMap.get(k);
			subMap.keySet().stream().sorted().forEach(sk -> {
				FunnelRow row = subMap.get(sk).unfold();
				rows.add(row);
				byValuesMap.put(sk, row.getByValues());
			});
		});
		funnelResponse.setDateList(timeList);
		funnelResponse.setRows(rows);
		funnelResponse.setByValuesList(new ArrayList<String[]>(byValuesMap.values()));
		funnelResponse.setPartial(partial);
		return funnelResponse;
	}

//	/**
//	 * 设置漏斗数据
//	 * 
//	 * @param dimConditions 维度条件
//	 * @param allReport     统计行
//	 * @return this
//	 */
//	public WindowFunnelResponseBuilder set(Map<Integer, DimCondition> dimensionMap,
//			List<Map<String, Object>> allReport) {
//		if (CollectionUtils.isEmpty(allReport)) {
//			return this;
//		}
//		allReport.forEach(row -> {
//			if (!row.containsKey(FunnelSqlConstant.BY_FIELD_ALIAS)) {
//				// 如不包含维度索引列则跳过
//				return;
//			}
//			int conditionIndex = Integer.parseInt(((String) row.getOrDefault(FunnelSqlConstant.BY_FIELD_ALIAS, "0")));
//			if (!dimensionMap.containsKey(conditionIndex)) {
//				// 如维度索引无对应键值也跳过
//				return;
//			}
//			String dimTime = (String) row.getOrDefault(FunnelSqlConstant.DIM_DATE_ALIAS, "");
//			if (StringUtils.isEmpty(dimTime)) {
//				dimTime = ALL;
//			}
//			if (!timeDimsMap.containsKey(dimTime)) {
//				timeDimsMap.put(dimTime, new HashMap<String, FunnelRow>());
//			}
//			// 单日维度字典
//			Map<String, FunnelRow> dailyDimsMap = timeDimsMap.get(dimTime);
//			String[] values = dimensionMap.get(conditionIndex).getValues();
//			mapMeasurement(row, getOrInitRow(dailyDimsMap, values));
//		});
//		return this;
//	}

	/**
	 * 设置维度别名清单
	 * 
	 * @param dimensionContext 维度上下文
	 * @return this
	 */
	public WindowFunnelResponseBuilder dimensions(DimensionContext dimensionContext) {
		List<String> aliases = new ArrayList<>();
		for (DimMetadata ed : dimensionContext.getEventDimensions()) {
			aliases.add(ed.getAlias());
		}
		for (DimMetadata ud : dimensionContext.getUserDimensions()) {
			aliases.add(ud.getAlias());
		}
		this.dimAliases = aliases.stream().sorted().toArray(String[]::new);
		return this;
	}

	/**
	 * 获取/初始化维度值组统计行
	 * 
	 * @param dailyDimsMap 单日行字典
	 * @param dimTime      时间纬度值
	 * @param dimValues    维度值组合
	 * @return
	 */
	private FunnelRow getOrInitRow(Map<String, FunnelRow> dailyDimsMap, String dimTime, String[] dimValues) {
		String dimValuesKey = String.join(VALUES_SPLITTER, dimValues);
		if (!dailyDimsMap.containsKey(dimValuesKey)) {
			FunnelRow row = new FunnelRow(funnelResponse.getEventNames().size());
			row.setByValues(dimValues);
			row.setDimDate(dimTime);
			dailyDimsMap.put(dimValuesKey, row);
			return row;
		} else {
			return dailyDimsMap.get(dimValuesKey);
		}
	}

	/**
	 * 初始化返回模型
	 *
	 * @param funnelAnalysis 漏斗查询模型
	 * @return 漏斗返回模型
	 */
	private FlatFunnelResponse init(FunnelAnalysis funnelAnalysis) {
		FlatFunnelResponse response = new FlatFunnelResponse();
		response.setEventNames(
				funnelAnalysis.getSteps().stream().map(l -> l.getEventName()).collect(Collectors.toList()));
		if (!CollectionUtils.isEmpty(funnelAnalysis.getByFields())) {
			response.setByFields(
					funnelAnalysis.getByFields().stream().map(f -> f.getField()).collect(Collectors.toList()));
		}
		return response;
	}

	/**
	 * 赋值统计值
	 * 
	 * @param statRow
	 * @param row
	 */
	private void mapMeasurement(Map<String, Object> statRow, FunnelRow row) {
		// 事件链深度
		int level_index = ((UnsignedInteger) statRow.getOrDefault(FunnelSqlConstant.LEVEL_INDEX, UnsignedInteger.ZERO))
				.intValue();
		if (level_index > 0 && level_index <= row.getCounts().length) {
			row.getCounts()[level_index
					- 1] = ((UnsignedLong) statRow.getOrDefault(FunnelSqlConstant.COUNT_0, UnsignedLong.ZERO))
							.longValue();
		}
	}

	/**
	 * 匹配维度值
	 * 
	 * @param row        返回行
	 * @param condition  维度条件集合
	 * @param dimAliases 维度key集合
	 * @return 纬度值集合
	 */
	private String[] matchDimValues(Map<String, Object> row, DimCondition condition, String[] dimAliases) {
		if (dimAliases == null || dimAliases.length == 0) {
			return new String[] { ALL };
		}
		String[] ret = new String[dimAliases.length];
		for (int i = 0; i < dimAliases.length; i++) {
			String paramKey = dimAliases[i] + "@" + condition.getIndex();
			if (row.containsKey(dimAliases[i])) {
				ret[i] = String.valueOf(row.get(dimAliases[i]));
			} else if (condition.getParamMap().containsKey(paramKey)) {
				ret[i] = String.valueOf(condition.getParamMap().get(paramKey));
			} else
				throw new IllegalArgumentException("维度匹配异常");
		}
		return ret;
	}

	/**
	 * 匹配维度值
	 * 
	 * @param row        返回行
	 * @param dimAliases 维度key集合
	 * @return 纬度值集合
	 */
	private String[] matchDimValues(Map<String, Object> row, String[] dimAliases) {
		if (dimAliases == null || dimAliases.length == 0) {
			return new String[] { ALL };
		}
		String[] ret = new String[dimAliases.length];
		for (int i = 0; i < dimAliases.length; i++) {
			if (!row.containsKey(dimAliases[i])) {
				throw new IllegalArgumentException("维度匹配异常");
			}
			ret[i] = row.get(dimAliases[i]) + "";
		}
		return ret;
	}

	/**
	 * 设置不完整标识
	 * 
	 * @param partial 是否不完整
	 * @return this
	 */
	public WindowFunnelResponseBuilder partial(boolean partial) {
		this.partial = partial;
		return this;
	}

	/**
	 * 设置漏斗数据
	 * 
	 * @param dimConditions 维度条件
	 * @param resultSet     统计行
	 * @return this
	 */
	public WindowFunnelResponseBuilder set(List<DimCondition> conditions, List<Map<String, Object>> resultSet) {
		if (CollectionUtils.isEmpty(resultSet)) {
			return this;
		}
		Map<Integer, DimCondition> dimensionMap = conditions.stream()
				.collect(Collectors.toMap(dc -> dc.getIndex(), dc -> dc));
		resultSet.forEach(row -> {
			if (!row.containsKey(FunnelSqlConstant.BY_FIELD_ALIAS)) {
				// 如不包含维度索引列则跳过
				return;
			}
			int conditionIndex = Integer.parseInt(((String) row.getOrDefault(FunnelSqlConstant.BY_FIELD_ALIAS, "0")));
			if (!dimensionMap.containsKey(conditionIndex)) {
				// 如维度索引无对应键值也跳过
				return;
			}
			String dimTime = (String) row.getOrDefault(FunnelSqlConstant.DIM_DATE_ALIAS, "");
			if (StringUtils.isEmpty(dimTime)) {
				dimTime = ALL;
			}
			if (DimensionType.week.equals(request.getDataType())) {
				dimTime = toFriendlyString(dimTime, request.getStartDate(), request.getEndDate());
			}
			if (!timeDimsMap.containsKey(dimTime)) {
				timeDimsMap.put(dimTime, new HashMap<String, FunnelRow>());
			}
			// 单日维度字典
			Map<String, FunnelRow> dailyDimsMap = timeDimsMap.get(dimTime);
			String[] values = matchDimValues(row, dimensionMap.get(conditionIndex), dimAliases);
			mapMeasurement(row, getOrInitRow(dailyDimsMap, dimTime, values));
		});
		return this;
	}

	/**
	 * 设置漏斗数据
	 *
	 * @param resultSet sql查询返回列表
	 * @return this
	 */
	public WindowFunnelResponseBuilder set(List<Map<String, Object>> resultSet) {
		if (CollectionUtils.isEmpty(resultSet)) {
			return this;
		}
		resultSet.forEach(row -> {
			String dimTime = (String) row.getOrDefault(FunnelSqlConstant.DIM_DATE_ALIAS, "");
			if (StringUtils.isEmpty(dimTime)) {
				dimTime = ALL;
			}
			if (DimensionType.week.equals(request.getDataType())) {
				dimTime = toFriendlyString(dimTime, request.getStartDate(), request.getEndDate());
			}
			if (!timeDimsMap.containsKey(dimTime)) {
				timeDimsMap.put(dimTime, new HashMap<String, FunnelRow>());
			}
			// 单日维度字典
			Map<String, FunnelRow> dailyDimsMap = timeDimsMap.get(dimTime);
			String[] values = matchDimValues(row, dimAliases);
			mapMeasurement(row, getOrInitRow(dailyDimsMap, dimTime, values));
		});
		return this;
	}

}
