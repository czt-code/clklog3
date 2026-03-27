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

package com.zcunsoft.clklog.api.models.eventanalysis;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.clickhouse.data.value.UnsignedLong;
import com.zcunsoft.clklog.api.models.eventanalysis.enums.DimensionType;
import com.zcunsoft.clklog.api.sql.model.FunnelSql;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.api.utils.TimeUtils;

/**
 * 漏斗返回模型构建器
 */
public class FunnelResponseBuilder {

	private final FunnelResponse funnelResponse;
	private final Map<String, FunnelDailyReport> byDateMap;
	private final List<String> byAlias;
	private static final String ALL = "$ALL";
	private static final String VALUES_SPLITTER = "..";
	private final Map<String, String[]> byValuesMap = new HashMap<>();
	private boolean partialContent = false;

	/**
	 * 私有构造器
	 *
	 * @param funnelAnalysis 漏斗查询模型
	 */
	private FunnelResponseBuilder(FunnelAnalysis funnelAnalysis) {
		this.funnelResponse = init(funnelAnalysis);
		AtomicInteger byFieldIndexer = new AtomicInteger(0);
		if (CollectionUtils.isEmpty(funnelAnalysis.getByFields())) {
			this.byAlias = new ArrayList<>();
		} else {
			this.byAlias = funnelAnalysis.getByFields().stream()
					.map(c -> FunnelSqlConstant.BY_FIELD_ALIAS + byFieldIndexer.getAndIncrement())
					.collect(Collectors.toList());
		}
		byDateMap = TimeUtils.buildDimensionMap(funnelAnalysis.getStartDate(), funnelAnalysis.getEndDate(),
				DimensionType.day, s -> new FunnelDailyReport());
		byDateMap.put(ALL, new FunnelDailyReport());
	}

	/**
	 * 初始化builder
	 *
	 * @param funnelAnalysis 漏斗查询模型
	 * @return builder示例
	 */
	public static FunnelResponseBuilder from(FunnelAnalysis funnelAnalysis) {
		return new FunnelResponseBuilder(funnelAnalysis);
	}

	/**
	 * 设置漏斗数据
	 *
	 * @param allReport sql查询返回列表
	 * @return this
	 */
	public FunnelResponseBuilder set(List<Map<String, Object>> allReport) {
		if (CollectionUtils.isEmpty(allReport)) {
			return this;
		} else if (allReport.size() >= FunnelSql.RESULT_SET_LIMIT) {
			partialContent = true;
		}
		Map<String, Map<String, Long[]>> dateMap = new HashMap<>();
		allReport.forEach(row -> {
			String dimDate = (String) row.getOrDefault(FunnelSqlConstant.DIM_DATE_ALIAS, null);
			if (StringUtils.isBlank(dimDate)) {
				return;
			}
			if (!dateMap.containsKey(dimDate)) {
				dateMap.put(dimDate, new HashMap<String, Long[]>());
			}
			Map<String, Long[]> dailyByValuesMap = dateMap.get(dimDate);
			if (CollectionUtils.isEmpty(byAlias)) {
				dailyByValuesMap.put(ALL, flatMeasurement(row, funnelResponse.getEventNames()));
				byValuesMap.put(ALL, new String[] { ALL });
			} else {
				String[] values = flatByValues(row, byAlias);
				String byValuesKey = String.join(VALUES_SPLITTER, values);
				dailyByValuesMap.put(byValuesKey, flatMeasurement(row, funnelResponse.getEventNames()));
				byValuesMap.put(byValuesKey, values);
			}
		});
		dateMap.entrySet().forEach(es -> {
			buildReport(byDateMap.get(es.getKey()), es.getValue());
		});
		return this;
	}

	/**
	 * 构建方法
	 *
	 * @return 漏斗返回模型
	 */
	public FunnelResponse build() {
		List<String> dateList = new ArrayList<>();
		List<FunnelDailyReport> reportList = new ArrayList<>();
		byDateMap.keySet().stream().sorted(Comparator.comparing(String::toString)).forEach(k -> {
			dateList.add(k);
			reportList.add(byDateMap.get(k));
		});
		funnelResponse.setDateList(dateList);
		funnelResponse.setFunnelDetail(reportList);
		List<String[]> byValuesList = new ArrayList<>();
		byValuesMap.entrySet().forEach(es -> {
			if (ALL.equals(es.getKey())) {
				byValuesList.add(0, es.getValue());
			} else {
				byValuesList.add(es.getValue());
			}
		});
		funnelResponse.setByValuesList(byValuesList);
		funnelResponse.setPartial(partialContent);
		return funnelResponse;
	}

	/**
	 * 初始化返回模型
	 *
	 * @param funnelAnalysis 漏斗查询模型
	 * @return 漏斗返回模型
	 */
	private FunnelResponse init(FunnelAnalysis funnelAnalysis) {
		FunnelResponse response = new FunnelResponse();
		response.setEventNames(
				funnelAnalysis.getSteps().stream().map(l -> l.getEventName()).collect(Collectors.toList()));
		if (!CollectionUtils.isEmpty(funnelAnalysis.getByFields())) {
			response.setByFields(
					funnelAnalysis.getByFields().stream().map(f -> f.getField()).collect(Collectors.toList()));
		}
		return response;
	}

	/**
	 * 根据度量字段解析度量值数组
	 *
	 * @param statRow            原始行
	 * @param measurementColumns 度量字段
	 * @return 度量值数组
	 */
	private Long[] flatMeasurement(Map<String, Object> statRow, List<String> measurementColumns) {
		if (Objects.isNull(statRow)) {
			return null;
		}
		Long[] ret = new Long[measurementColumns.size()];
		for (int i = 0; i < measurementColumns.size(); i++) {
			ret[i] = ((UnsignedLong) statRow.getOrDefault(FunnelSqlConstant.MEASUREMENT_ALIAS_PREFIX + "_l" + i,
					UnsignedLong.ZERO)).longValue();
		}
		return ret;
	}

	/**
	 * 根据维度字段解析维度值数组
	 *
	 * @param statRow 原始行
	 * @param byAlias 维度字段集合
	 * @return 维度值数组
	 */
	private String[] flatByValues(Map<String, Object> statRow, List<String> byAlias) {
		if (Objects.isNull(statRow)) {
			return null;
		}
		if (!UnsignedLong.ZERO.equals(statRow.getOrDefault(FunnelSqlConstant.GROUPING_TAG, UnsignedLong.ONE))) {
			// 小计行
			return new String[] { ALL };
		} else {
			List<String> values = new ArrayList<>();
			for (int i = 0; i < byAlias.size(); i++) {
				values.add((String) statRow.getOrDefault(byAlias.get(i), ""));
			}
			return values.toArray(new String[0]);
		}
	}

	/**
	 * 构建单日报告
	 *
	 * @param fdr              单日报告对象
	 * @param dailyByValuesMap 每日度量值map
	 */
	private void buildReport(FunnelDailyReport fdr, Map<String, Long[]> dailyByValuesMap) {
		final List<FunnelLayerReport> steps = new ArrayList<>();
		for (int i = 0; i < funnelResponse.getEventNames().size(); i++) {
			FunnelLayerReport flr = new FunnelLayerReport();
			flr.setEventName(funnelResponse.getEventNames().get(i));
			steps.add(flr);
		}
		fdr.setSteps(steps);
		// build overview
		byValuesMap.entrySet().forEach(es -> {
			List<FunnelLayerOverview> overviews = new ArrayList<>();
			Float completionRate = 100f;
			if (dailyByValuesMap.containsKey(es.getKey())) {
				Long[] measurements = dailyByValuesMap.get(es.getKey());
				for (int i = 0; i < measurements.length; i++) {
					FunnelLayerOverview flo = new FunnelLayerOverview();
					long convertedUser = measurements[i];
					long lastConvertedUser = measurements[Math.max(i - 1, 0)];
					flo.setConvertedUser(convertedUser);
					Float conversionRatio = lastConvertedUser > 0 ? convertedUser * 1f / lastConvertedUser : 0f;
					flo.setConversionRate(conversionRatio * 100f);
					completionRate *= conversionRatio;
					flo.setCompletionRate(completionRate);
					overviews.add(flo);
				}
			} else {
				for (int i = 0; i < steps.size(); i++) {
					overviews.add(new FunnelLayerOverview());
				}
			}
			if (ALL.equals(es.getKey())) {
				// 汇总行放首行
				fdr.getOverview().add(0, overviews);
			} else {
				fdr.getOverview().add(overviews);
			}
		});

		// build steps
		for (int i = 0; i < fdr.getOverview().size(); i++) {
			for (int j = 0; j < fdr.getOverview().get(i).size(); j++) {
				FunnelLayerReport flr = fdr.getSteps().get(j);
				FunnelLayerRow row = new FunnelLayerRow();
				row.setConvertedUser(fdr.getOverview().get(i).get(j).getConvertedUser());
//				row.setNextConvertedUser(fdr.getOverview().get(i)
//						.get(Math.min(j + 1, fdr.getOverview().get(i).size() - 1)).getConvertedUser());
				flr.getRows().add(row);
			}
		}
	}

}
