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

package com.zcunsoft.clklog.api.services;

import com.clickhouse.data.value.UnsignedLong;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.zcunsoft.clklog.api.constant.Constants;
import com.zcunsoft.clklog.api.models.eventanalysis.*;
import com.zcunsoft.clklog.api.models.eventanalysis.enums.DimensionType;
import com.zcunsoft.clklog.api.services.utils.CustomAnalysisSqlBuilder;
import com.zcunsoft.clklog.api.sql.CumulativeFunnelSqlBuilder;
import com.zcunsoft.clklog.api.sql.DimensionContext;
import com.zcunsoft.clklog.api.sql.WindowFunnelResponseBuilder;
import com.zcunsoft.clklog.api.sql.WindowFunnelSqlBuilder;
import com.zcunsoft.clklog.api.sql.model.DimCondition;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.api.utils.Formatters;
import com.zcunsoft.clklog.api.utils.TimeUtils;
import com.zcunsoft.clklog.common.utils.ObjectMapperUtil;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 自定义事件分析服务
 */
@Slf4j
@Service
public class EventCustomAnalysisServiceImpl implements IEventCustomAnalysisService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final NamedParameterJdbcTemplate clickHouseJdbcTemplate;

	private final ObjectMapperUtil objectMapper;

	private final EventStorage eventStorage;

	private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

	public EventCustomAnalysisServiceImpl(NamedParameterJdbcTemplate clickHouseJdbcTemplate,
			ObjectMapperUtil objectMapper, EventStorage eventStorage) {
		this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
		this.objectMapper = objectMapper;
		this.eventStorage = eventStorage;
	}

	@Override
	public GetCustomAnalysisResponse customAnalysis(CustomAnalysis customAnalysis) {
		GetCustomAnalysisResponse response = new GetCustomAnalysisResponse();
		try {
			CustomAnalysisSql customAnalysisSql = CustomAnalysisSqlBuilder.from(customAnalysis, eventStorage.type())
					.buildCustomAnalysisSql();

			logger.info(customAnalysisSql.getSql());
			GetCustomAnalysisResponseData responseData = new GetCustomAnalysisResponseData();
			List<Map<String, Object>> result = clickHouseJdbcTemplate.queryForList(customAnalysisSql.getSql(),
					new MapSqlParameterSource());
			ResultDetail resultDetail = assemblyResultDetail(customAnalysis, customAnalysisSql, result);
			responseData.setResultDetail(resultDetail);

			logger.info(customAnalysisSql.getRollupSql());
			List<Map<String, Object>> rollupResult = clickHouseJdbcTemplate
					.queryForList(customAnalysisSql.getRollupSql(), new MapSqlParameterSource());
			ResultDetail rollupResultDetail = assemblyRollupResultDetail(customAnalysis, customAnalysisSql,
					rollupResult);
			responseData.setRollupResult(rollupResultDetail);

			response.setData(responseData);
		} catch (Exception ex) {
			logger.error("customAnalysis error", ex);
			response.setCode(500);
			response.setMsg("操作失败");
		}
		return response;
	}

	private String genFrame(String[] frame, String start, String end) {
		String newSery = frame[0];
		if (frame[0].compareTo(start) <= 0) {
			newSery = start;
		}
		if (frame[1].compareTo(end) >= 0) {
			newSery += " " + end;
		} else {
			newSery += " " + frame[1];
		}
		return newSery;
	}

	private ResultDetail assemblyResultDetail(CustomAnalysis customAnalysis, CustomAnalysisSql customAnalysisSql,
			List<Map<String, Object>> result) {
		return assemblyResult(customAnalysis, customAnalysisSql, result, customAnalysisSql.getSeries());
	}

	private ResultDetail assemblyRollupResultDetail(CustomAnalysis customAnalysis, CustomAnalysisSql customAnalysisSql,
			List<Map<String, Object>> result) {
		return assemblyResult(customAnalysis, customAnalysisSql, result, null);
	}

	private ResultDetail assemblyResult(CustomAnalysis customAnalysis, CustomAnalysisSql customAnalysisSql,
			List<Map<String, Object>> result, List<String> seryColumnList) {
		ResultDetail resultDetail = new ResultDetail();

		List<String> measureColumnList = customAnalysisSql.getMeasureColumn();
		List<String> byFieldColumnList = customAnalysisSql.getByFieldColumn();
		resultDetail.setByFields(byFieldColumnList);

		List<List<String>> series = genSeries(customAnalysis);

		if (seryColumnList == null) {
			List<String> sery = series.get(0);
			series.clear();
			series.add(sery);
		}

		List<ResultDetailRow> resultDetailRowList = new ArrayList<>();

		// mapItem <byfields, <series, valueList>>
		TreeMap<ByFieldResponse, HashMap<List<String>, List<Object>>> mapItem = new TreeMap<>();

		for (Map<String, Object> map : result) {
			// 拼接 seryKey
			List<String> seryList = new ArrayList<>();
			if (seryColumnList != null) {
				for (String column : seryColumnList) {
					seryList.add(map.get(column).toString());
				}
			} else {
				seryList = series.get(0);
			}

			// 拼接byfield
			List<Object> byFieldList = new ArrayList<>();
			for (String byFieldColumn : byFieldColumnList) {
				Object byFieldVal = map.get(byFieldColumn);
				if (byFieldVal == null) {
					byFieldList.add(null);
				} else {
					byFieldList.add(byFieldVal.toString());
				}
			}
			// value array
			String fieldkey = "";
			try {
				fieldkey = objectMapper.writeValueAsString(byFieldList);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}
			ByFieldResponse byFieldResponse = new ByFieldResponse();
			byFieldResponse.setByFieldKey(fieldkey);
			byFieldResponse.setByFieldValues(byFieldList);
			List<Object> valList = new ArrayList<>();
			for (String measureColumn : customAnalysisSql.getMeasureColumn()) {
				valList.add(map.get(measureColumn));
			}
			// build byfield map
			if (mapItem.containsKey(byFieldResponse)) {
				mapItem.get(byFieldResponse).put(seryList, valList);
			} else {
				HashMap<List<String>, List<Object>> mapSubItem = new HashMap<>();
				mapSubItem.put(seryList, valList);
				mapItem.put(byFieldResponse, mapSubItem);
			}
		}
		// distinct series
		List<String> seryList = series.stream().map(m -> String.join(" ", m)).collect(Collectors.toList());
		seryList = seryList.stream().sorted().collect(Collectors.toList());

		List<String> newSeryList = new ArrayList<>();
		// week和month的情况，生成范围
		String start = yMdFORMAT.get().format(customAnalysis.getStartDate());
		String end = yMdFORMAT.get().format(customAnalysis.getEndDate());
		for (String sery : seryList) {
			if (DimensionType.week.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
				String[] weekFrame = TimeUtils.getWeekTimeFrame(Timestamp.valueOf(sery + " 00:00:00"));
				newSeryList.add(genFrame(weekFrame, start, end));
			} else if (DimensionType.month.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
				String[] monthFrame = TimeUtils.getMonthTimeFrame(Timestamp.valueOf(sery + " 00:00:00"));
				newSeryList.add(genFrame(monthFrame, start, end));
			} else {
				newSeryList.add(sery);
			}
		}
		resultDetail.setSeries(newSeryList);

		// assembly values array
		for (ByFieldResponse byFieldItem : mapItem.keySet()) {
			ResultDetailRow rdr = new ResultDetailRow();
			rdr.setByValues(byFieldItem.getByFieldValues());
			rdr.setValues(new ArrayList<>());
			for (List<String> sery : series) {
				if (mapItem.get(byFieldItem).containsKey(sery)) {
					rdr.getValues().add(mapItem.get(byFieldItem).get(sery));
				} else {
					rdr.getValues().add(Arrays.asList(new Object[measureColumnList.size()]));
				}
			}
			resultDetailRowList.add(rdr);
		}

		resultDetail.setRows(resultDetailRowList);
		return resultDetail;
	}

	private List<List<String>> genSeries(CustomAnalysis customAnalysis) {
		List<List<String>> series = new ArrayList<>();
		Timestamp temp = customAnalysis.getStartDate();
		do {
			if (DimensionType.hour.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
				for (int i = 0; i < 24; i++) {
					List<String> sery = new ArrayList<>();
					sery.add(yMdFORMAT.get().format(temp));
					sery.add(String.valueOf(100 + i).substring(1));
					series.add(sery);
				}
			} else if (DimensionType.day.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
				List<String> sery = new ArrayList<>();
				sery.add(yMdFORMAT.get().format(temp));
				series.add(sery);
			} else if (DimensionType.week.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
				List<String> sery = new ArrayList<>();
				sery.add(TimeUtils.getFirstDayOfWeek(temp));
				if (!series.contains(sery)) {
					series.add(sery);
				}
			} else if (DimensionType.month.getValue().equalsIgnoreCase(customAnalysis.getDataType())) {
				List<String> sery = new ArrayList<>();
				sery.add(yMdFORMAT.get().format(temp).substring(0, 8) + "01");
				if (!series.contains(sery)) {
					series.add(sery);
				}
			}
			temp = new Timestamp(temp.getTime() + DateUtils.MILLIS_PER_DAY);
		} while (!temp.after(customAnalysis.getEndDate()));
		return series;
	}

	@Resource
	IAsyncTaskService asyncTaskService;

//	@Override
//	public FunnelResponse funnelAnalysis(FunnelAnalysis funnelAnalysis, String instanceId) {
//		if (CollectionUtils.isEmpty(funnelAnalysis.getSteps())
//				|| funnelAnalysis.getSteps().size() > Constants.FUNNEL_LIMIT) {
//			// 限制层数
//			throw new IllegalArgumentException("漏斗层不能为空且不能超过" + Constants.FUNNEL_LIMIT + "层");
//		}
//
//		MapSqlParameterSource paramMap = new MapSqlParameterSource();
//		paramMap.addValue("afterDate", Formatters.toDateString(funnelAnalysis.getStartDate()));
//		String endDateStr = Formatters.toDateString(funnelAnalysis.getEndDate());
//		paramMap.addValue("beforeDate", endDateStr);
//		FunnelWindow dayWindow = funnelAnalysis.getWindow().roundUpToDay();
//		if (dayWindow.getNumeral() == 0) {
//			paramMap.addValue("beforeDateWithWindow", Formatters.toDateString(funnelAnalysis.getEndDate()));
//		} else {
//			paramMap.addValue("beforeDateWithWindow",
//					LocalDate.parse(endDateStr).plusDays(dayWindow.getNumeral()).toString());
//		}
//		paramMap.addValue("projectName", funnelAnalysis.getProjectName());
//
//		FunnelSql funnelSql = FunnelSqlBuilder.from(funnelAnalysis).build();
//		String sql = funnelSql.assemble(false);
////		asyncTaskService.updateProgress(instanceId, 10, "漏斗sql组装完成");
//		logger.debug(sql);
//		List<Map<String, Object>> result = clickHouseJdbcTemplate.queryForList(sql, paramMap);
//		asyncTaskService.updateProgress(instanceId, 40, "汇总数据查询完成");
//
//		String byFieldsSql = funnelSql.assemble(true);
//		logger.debug(byFieldsSql);
//		List<Map<String, Object>> byFieldsResult = clickHouseJdbcTemplate.queryForList(byFieldsSql, paramMap);
//		asyncTaskService.updateProgress(instanceId, 90, "日期维度查询完成");
//
//		FunnelResponse fr = FunnelResponseBuilder.from(funnelAnalysis).set(result).set(byFieldsResult).build();
//		return fr;
//	}

	@Override
	public FlatFunnelResponse funnelAnalysis(FunnelAnalysis funnelAnalysis, String instanceId) {
		if (CollectionUtils.isEmpty(funnelAnalysis.getSteps())
				|| funnelAnalysis.getSteps().size() > Constants.FUNNEL_LIMIT) {
			// 限制层数
			throw new IllegalArgumentException("漏斗层不能为空且不能超过" + Constants.FUNNEL_LIMIT + "层");
		}

		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("afterDate", Formatters.toDateString(funnelAnalysis.getStartDate()));
		String endDateStr = Formatters.toDateString(funnelAnalysis.getEndDate());
		paramMap.addValue("beforeDate", endDateStr);
		paramMap.addValue("projectName", funnelAnalysis.getProjectName());

		List<Map<String, Object>> result;
		WindowFunnelSqlBuilder fsb = new WindowFunnelSqlBuilder(funnelAnalysis);
		DimensionContext context = fsb.getDimensionContext();
		WindowFunnelResponseBuilder frb = WindowFunnelResponseBuilder.from(funnelAnalysis).dimensions(context);

//		#以下为累加维度值方案，速度过慢暂不使用
//		if (context.getEventDimensions() != null && context.getEventDimensions().length > 0) {
//			String estimateSql = eventStorage.bind(fsb.estimateTotalEvents(), funnelAnalysis.getProjectName());
//			result = clickHouseJdbcTemplate.queryForList(estimateSql, paramMap);
//			asyncTaskService.updateProgress(instanceId, 20, "维度数据估算完成");
//			if (isCumulative(result)) {
//				fsb = new CumulativeFunnelSqlBuilder(funnelAnalysis);
//				// 累加
//				String dimSql = eventStorage.bind(context.combinationQuery().build(), funnelAnalysis.getProjectName());
//				logger.info(dimSql);
//				List<DimCondition> dims = context.box(clickHouseJdbcTemplate.queryForList(dimSql, paramMap));
//
//				int batch = 50, limit = 1000;
//				for (int i = 0; i < dims.size(); i += batch) {
//					// 上限取1000条
//					if (i >= limit) {
//						frb.partial(true);
//						break;
//					}
//					List<DimCondition> subList = dims.subList(i, Math.min(i + batch, dims.size()));
//					String sql = eventStorage.bind(fsb.conditions(subList).build(), funnelAnalysis.getProjectName());
//					logger.info(sql);
//					final MapSqlParameterSource dimParamMap = new MapSqlParameterSource();
//					dimParamMap.addValues(paramMap.getValues());
//					// 设置条件param
//					subList.stream().flatMap(c -> c.getParamMap().entrySet().stream()).forEach(kv -> {
//						dimParamMap.addValue(kv.getKey(), kv.getValue());
//					});
//					frb.set(subList, clickHouseJdbcTemplate.queryForList(sql, dimParamMap));
//				}
//				return frb.build();
//			}
//		}
//		#累加维度值方案结束

		String sql = eventStorage.bind(fsb.build(), funnelAnalysis.getProjectName());
		log.info(instanceId + ":" + sql);
		result = clickHouseJdbcTemplate.queryForList(sql, paramMap);
		if (result.size() >= WindowFunnelSqlBuilder.RESULT_LIMIT) {
			frb.partial(true);
		}
		frb.set(result);
		asyncTaskService.updateProgress(instanceId, 90, "维度数据查询完成");

		return frb.build();
	}

	@Value("${clklog-api.funnel.critical-point:50000}")
	private Long FUNNEL_CRITICAL_POINT;

	/**
	 * 判断漏斗查询是否需要累计计算
	 * 
	 * @param resultMap 总事件数查询结果
	 * @return 是否需要逐步计算
	 */
	private boolean isCumulative(List<Map<String, Object>> resultMap) {
		if (CollectionUtils.isEmpty(resultMap) || !resultMap.get(0).containsKey(FunnelSqlConstant.COUNT_0)) {
			return false;
		}
		long eventCount = ((UnsignedLong) resultMap.get(0).getOrDefault(FunnelSqlConstant.COUNT_0, UnsignedLong.ZERO))
				.longValue();
		return eventCount > FUNNEL_CRITICAL_POINT;
	}

}
