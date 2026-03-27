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

package com.zcunsoft;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.ContextConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zcunsoft.clklog.App;
import com.zcunsoft.clklog.api.models.enums.FunnelWindowUnit;
import com.zcunsoft.clklog.api.models.eventanalysis.FlatFunnelResponse;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelAnalysis;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelLayer;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelWindow;
import com.zcunsoft.clklog.api.services.IEventCustomAnalysisService;
import com.zcunsoft.clklog.api.sql.WindowFunnelSqlBuilder;
import com.zcunsoft.clklog.api.sql.model.FunnelMeasurement;
import com.zcunsoft.clklog.sql.models.ByField;
import com.zcunsoft.clklog.sql.models.Filter;
import com.zcunsoft.clklog.sql.utils.EventStorage;

@ContextConfiguration(classes = App.class)
@SpringBootTest
class WindowFunnelTests {

	@Test
	void contextLoads() {
	}

	@Resource
	private NamedParameterJdbcTemplate clickHouseJdbcTemplate;

	@Resource
	private IEventCustomAnalysisService eventCustomAnalysisService;

	@Resource
	private EventStorage eventStorage;

	@Test
	void testBind() throws Exception {
//		String raw = "SELECT count(1) AS total,_by_field_,_dim_date_,level_index FROM ( SELECT _by_field_,_dim_date_,arrayWithConstant(CAST(ifNull(level, 0), 'Int32'), 1) AS levels,arrayJoin(arrayEnumerate(levels)) AS level_index FROM (WITH  SELECT user_id,groupArrayDistinct(${ep_itemName}) AS _trace_id_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'BuyServiceClick')  GROUP BY user_id AS (_trace_) SELECT user_id,_dim_date_,arrayJoin(_trace_._trace_head_) AS _trace_head_,'0' AS _by_field_,windowFunnel(86400)(log_time, event_name ='$pageview', event_name ='$WebClick', event_name ='BuyServiceClick', event_name ='PaySuccess') AS level FROM ( SELECT user_id,_dim_date_ FROM ( SELECT log_time,event_name,user_id,formatDateTime(date_add(second, 28800, log_time), '%Y-%m-%d') AS _dim_date_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = '$pageview')  UNION ALL  SELECT log_time,event_name,user_id,formatDateTime(arrayJoin(arrayFilter(x -> x >= :afterDate, _dim_date_)), '%Y-%m-%d') AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,timeSlots(date_add(second, -57600, log_time), 86400, 86400) AS _dim_date_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = '$WebClick') ) AS ts_1 WHERE  1=1  UNION ALL  SELECT log_time,event_name,user_id,${ep_itemName} AS _trace_id_,formatDateTime(arrayJoin(arrayFilter(x -> x >= :afterDate, _dim_date_)), '%Y-%m-%d') AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,${ep_itemName} AS _trace_id_,timeSlots(date_add(second, -57600, log_time), 86400, 86400) AS _dim_date_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'BuyServiceClick') ) AS ts_2 WHERE  1=1  UNION ALL  SELECT log_time,event_name,user_id,${ep_itemName} AS _trace_id_,formatDateTime(arrayJoin(arrayFilter(x -> x >= :afterDate, _dim_date_)), '%Y-%m-%d') AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,${ep_itemName} AS _trace_id_,timeSlots(date_add(second, -57600, log_time), 86400, 86400) AS _dim_date_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'PaySuccess') ) AS ts_3 WHERE  1=1 ) AS u0 WHERE  1=1 ) AS p0 WHERE  1=1 ) AS g0 WHERE  1=1 ) AS g1 WHERE  1=1  GROUP BY _by_field_,_dim_date_,level_index";
		String raw =" SELECT count(1) AS total,_by_field_,_dim_date_,level_index FROM ( SELECT _by_field_,_dim_date_,arrayWithConstant(CAST(ifNull(level, 0), 'Int32'), 1) AS levels,arrayJoin(arrayEnumerate(levels)) AS level_index FROM ( SELECT user_id,_dim_date_,'0' AS _by_field_,windowFunnel(86400)(log_time, event_name ='$pageview', event_name ='$WebClick', event_name ='SearchButtonClick', event_name ='BuyServiceClick', event_name ='PaySuccess') AS level FROM ( SELECT log_time,event_name,user_id,${ep_$country:String} AS dim_1_1,null AS _trace_id_,formatDateTime(date_add(second, 28800, log_time), '%Y-%m-%d') AS _dim_date_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = '$pageview')  UNION ALL  SELECT log_time,event_name,user_id,dim_1_1,_trace_id_,formatDateTime(arrayJoin(arrayFilter(x -> x >= :afterDate, _dim_date_)), '%Y-%m-%d') AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1_1,null AS _trace_id_,timeSlots(date_add(second, -57600, log_time), 86400, 86400) AS _dim_date_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = '$WebClick') ) AS ts_1 WHERE  1=1  UNION ALL  SELECT log_time,event_name,user_id,dim_1_1,_trace_id_,formatDateTime(arrayJoin(arrayFilter(x -> x >= :afterDate, _dim_date_)), '%Y-%m-%d') AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1_1,null AS _trace_id_,timeSlots(date_add(second, -57600, log_time), 86400, 86400) AS _dim_date_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'SearchButtonClick') ) AS ts_2 WHERE  1=1  UNION ALL  SELECT log_time,event_name,user_id,dim_1_1,_trace_id_,formatDateTime(arrayJoin(arrayFilter(x -> x >= :afterDate, _dim_date_)), '%Y-%m-%d') AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1_1,null AS _trace_id_,timeSlots(date_add(second, -57600, log_time), 86400, 86400) AS _dim_date_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'BuyServiceClick') ) AS ts_3 WHERE  1=1  UNION ALL  SELECT log_time,event_name,user_id,dim_1_1,_trace_id_,formatDateTime(arrayJoin(arrayFilter(x -> x >= :afterDate, _dim_date_)), '%Y-%m-%d') AS _dim_date_ FROM ( SELECT log_time,event_name,user_id,null AS dim_1_1,null AS _trace_id_,timeSlots(date_add(second, -57600, log_time), 86400, 86400) AS _dim_date_ FROM ${log_event} AS log_event WHERE  1=1  AND (project_name = :projectName)  AND (stat_date >= :afterDate)  AND (stat_date <= :beforeDate)  AND (event_name = 'PaySuccess') ) AS ts_4 WHERE  1=1 ) AS u0 WHERE  1=1  GROUP BY GROUPING SETS ((user_id),(user_id,_dim_date_))) AS g0 WHERE  1=1 ) AS g1 WHERE  1=1  GROUP BY _by_field_,_dim_date_,level_index\r\n"
				;
		System.out.println(eventStorage.bind(raw, "hqq"));
		assertThat(true);
	}

	@Test
	void testFunnel5() throws Exception {
		System.out.println(ZonedDateTime.now().getOffset().getTotalSeconds());
		System.out.println("## testFunnel5");

		FunnelAnalysis fa = new FunnelAnalysis();
		fa.setSteps(prepareFunnel1to5(false));
		FunnelWindow funnelWindow = new FunnelWindow();
		funnelWindow.setUnit(FunnelWindowUnit.DAY);
		funnelWindow.setNumeral(7);
		fa.setWindow(funnelWindow);
		fa.setMeasurement(FunnelMeasurement.PV);

		fa.setStartDate(LocalDate.of(2026, 2, 1));
		fa.setEndDate(LocalDate.of(2026, 2, 1));

		System.out.println("### 无维度");

		String sql = new WindowFunnelSqlBuilder(fa).build();
		System.out.println(replaceParams(sql));

		System.out.println("### 单维度");

//		ByField dim1 = new ByField();
//		dim1.setField("eventfunnel98.$brand");
//		dim1.setFieldType("String");
////		bf.setField("up_1");
////		bf.setFieldType("String");
//		fa.setByFields(Arrays.asList(dim1));
//
//		FunnelSql funnelSql1 = FunnelSqlBuilder.from(fa).build();
//		System.out.println(replaceParams(funnelSql1.assemble(false)));
////		System.out.println(funnelSql1.assemble(true));
//
//		System.out.println("### 双维度");
//
//		ByField dim2 = new ByField();
//		dim2.setField("eventfunnel97.$model");
//		dim2.setFieldType("String");
//
//		fa.setByFields(Arrays.asList(dim1, dim2));
//
//		FunnelSql funnelSql2 = FunnelSqlBuilder.from(fa).build();
//		System.out.println(replaceParams(funnelSql2.assemble(false)));
////		System.out.println(funnelSql2.assemble(true));
//
////		String filterJson = "{\"filters\":[{\"conditions\":[{\"field\":\"step1.$app_id\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"123\",\"455\",\"678\"]},{\"field\":\"$country\",\"dataType\":\"STRING\",\"function\":\"equal\",\"fieldType\":\"user_property\",\"params\":[\"444\"]}],\"relation\":\"and\"},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]}],\"relation\":\"or\"}";
////		Filter filter = mapper.readValue(filterJson, Filter.class);
////		fa.setFilter(filter);

		System.out.println("## testFunnel5");
		assertThat(true);
	}

	@Test
	void testDim() throws Exception {
		System.out.println("## testDim");

		FunnelAnalysis fa = new FunnelAnalysis();
		fa.setProjectName("hqq");
		fa.setSteps(prepareHqq(false));
		FunnelWindow funnelWindow = new FunnelWindow();
		funnelWindow.setUnit(FunnelWindowUnit.DAY);
		funnelWindow.setNumeral(1);
		fa.setWindow(funnelWindow);
		fa.setMeasurement(FunnelMeasurement.PV);

		fa.setStartDate(LocalDate.of(2025, 5, 1));
		fa.setEndDate(LocalDate.of(2025, 5, 3));

		ByField dim1 = new ByField();
		dim1.setField("$WebClick.$lib");
		dim1.setFieldType("String");
		ByField dim2 = new ByField();
		dim2.setField("$WebClick.$city");
//		dim2.setFieldType("String");
		dim2.setFieldType("event_property");
//		ByField dim3 = new ByField();
//		dim3.setField("SearchButtonClick.$city");
//		dim3.setFieldType("String");
//		fa.setByFields(Arrays.asList(dim2));
//		fa.setByFields(Arrays.asList(dim1,dim2));

		FlatFunnelResponse foo = eventCustomAnalysisService.funnelAnalysis(fa, UUID.randomUUID().toString());

		ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
		System.out.println(mapper.writeValueAsString(foo));

		System.out.println("## testDim");
		assertThat(true);
	}

	String replaceParams(String sql) {
		return sql.replace(":projectName", "'clklogapp'").replace(":afterDate", "'2026-01-01'")
				.replace(":beforeDateWithWindow", "'2026-01-31'").replace(":beforeDate", "'2026-01-31'");
	}

	FunnelLayer prepareFunnel(String eventName, boolean useRelative) {
		FunnelLayer ret = new FunnelLayer();
		ret.setEventName(eventName);
//		String filterJson = "{  \"filters\":[         {            \"conditions\":[               {                  \"field\":\"brand\",                  \"dataType\":\"STRING\",                  \"fieldType\":\"event_property\",                  \"function\":\"equal\",                  \"params\":[                     \"abc\"                  ]               }            ]         }      ]   }";
//		Filter filter = mapper.readValue(filterJson, Filter.class);
		ret.setFilter(new Filter());
		if (useRelative) {
			ret.setRelevanceField("model");
		}
		return ret;
	}

	List<FunnelLayer> prepareHqq(boolean useRelative) {
		return Arrays.asList(prepareFunnel("$pageview", useRelative), prepareFunnel("$WebClick", useRelative),
				prepareFunnel("SearchButtonClick", useRelative), prepareFunnel("BuyServiceClick", useRelative),
				prepareFunnel("PaySuccess", useRelative));
	}

	List<FunnelLayer> prepareFunnel1to5(boolean useRelative) {
		return Arrays.asList(prepareFunnel("eventfunnel98", useRelative), prepareFunnel("eventfunnel97", useRelative),
				prepareFunnel("eventfunnel96", useRelative), prepareFunnel("eventfunnel95", useRelative),
				prepareFunnel("eventfunnel94", useRelative));
	}

	List<FunnelLayer> prepareFunnel6to10(boolean useRelative) {
		return Arrays.asList(prepareFunnel("eventfunnel93", useRelative), prepareFunnel("eventfunnel92", useRelative),
				prepareFunnel("eventfunnel91", useRelative), prepareFunnel("eventfunnel90", useRelative),
				prepareFunnel("eventfunnel89", useRelative));
	}

	List<FunnelLayer> prepareFunnel11to15(boolean useRelative) {
		return Arrays.asList(prepareFunnel("eventfunnel88", useRelative), prepareFunnel("eventfunnel87", useRelative),
				prepareFunnel("eventfunnel86", useRelative), prepareFunnel("eventfunnel85", useRelative),
				prepareFunnel("eventfunnel84", useRelative));
	}

}
