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

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.ContextConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zcunsoft.clklog.App;
import com.zcunsoft.clklog.api.models.enums.FunnelWindowUnit;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelAnalysis;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelLayer;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelResponse;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelResponseBuilder;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelWindow;
import com.zcunsoft.clklog.api.services.utils.FunnelSqlBuilder;
import com.zcunsoft.clklog.api.sql.model.FunnelMeasurement;
import com.zcunsoft.clklog.api.sql.model.FunnelSql;
import com.zcunsoft.clklog.sql.models.ByField;
import com.zcunsoft.clklog.sql.models.Filter;

@ContextConfiguration(classes = App.class)
@SpringBootTest
class ClickHouseTests {

	@Test
	void contextLoads() {
	}

	@Resource
	private NamedParameterJdbcTemplate clickHouseJdbcTemplate;

//	@Test
	void testQuery() throws Exception {
//		System.out.println(Formatters.toDateTimeString(Instant.now()));
		ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
		FunnelLayer layer1 = new FunnelLayer();
		layer1.setEventName("step1");
//		String filterJson = "{  \"filters\":[         {            \"conditions\":[               {                  \"field\":\"brand\",                  \"dataType\":\"STRING\",                  \"fieldType\":\"event_property\",                  \"function\":\"equal\",                  \"params\":[                     \"abc\"                  ]               }            ]         }      ]   }";
//		Filter filter = mapper.readValue(filterJson, Filter.class);
		layer1.setFilter(new Filter());
		layer1.setRelevanceField("brand");

		FunnelLayer layer2 = new FunnelLayer();
		layer2.setEventName("step2");
		layer2.setFilter(new Filter());

		FunnelLayer layer3 = new FunnelLayer();
		layer3.setEventName("step3");
		layer3.setFilter(new Filter());
		layer3.setRelevanceField("brand");

		FunnelLayer layer4 = new FunnelLayer();
		layer4.setEventName("step4");
		layer4.setFilter(new Filter());

		FunnelLayer layer5 = new FunnelLayer();
		layer5.setEventName("step5");
		layer5.setFilter(new Filter());
		layer5.setRelevanceField("brand");

		FunnelAnalysis fa = new FunnelAnalysis();
		fa.setSteps(Arrays.asList(layer1, layer2, layer3, layer4, layer5));
		FunnelWindow funnelWindow = new FunnelWindow();
		funnelWindow.setUnit(FunnelWindowUnit.HOUR);
		funnelWindow.setNumeral(12);
		fa.setWindow(funnelWindow);
		fa.setMeasurement(FunnelMeasurement.PV);

		ByField bf = new ByField();
		bf.setField("step1.brand");
		bf.setFieldType("String");
//		bf.setField("up_1");
//		bf.setFieldType("String");
		fa.setByFields(Arrays.asList(bf));

		fa.setStartDate(LocalDate.of(2024, 7, 7));
		fa.setEndDate(LocalDate.of(2024, 7, 12));

		String filterJson = "{\"filters\":[{\"conditions\":[{\"field\":\"step1.$app_id\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"123\",\"455\",\"678\"]},{\"field\":\"$country\",\"dataType\":\"STRING\",\"function\":\"equal\",\"fieldType\":\"user_property\",\"params\":[\"444\"]}],\"relation\":\"and\"},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]}],\"relation\":\"or\"}";
		Filter filter = mapper.readValue(filterJson, Filter.class);
		fa.setFilter(filter);

		FunnelSql funnelSql = FunnelSqlBuilder.from(fa).build();
		System.out.println(Instant.now());
		String sql = funnelSql.assemble(false);
		System.out.println(sql);

		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("afterDate", "2024-07-07");
		paramMap.addValue("beforeDate", "2024-07-12");
		paramMap.addValue("beforeDateWithWindow", "2024-07-13");
		paramMap.addValue("projectName", "funneltest");
		List<Map<String, Object>> result = clickHouseJdbcTemplate.queryForList(sql, paramMap);

		System.out.println(mapper.writeValueAsString(result));

		String dateSql = funnelSql.assemble(true);
		List<Map<String, Object>> result1 = clickHouseJdbcTemplate.queryForList(dateSql, paramMap);
//		System.out.println(mapper.writeValueAsString(result1));
		System.out.println(Instant.now());
		FunnelResponse fr = FunnelResponseBuilder.from(fa).set(result)/* .set(result1) */.build();
		System.out.println(Instant.now());
		System.out.println(mapper.writeValueAsString(fr));
		assertThat(true);
	}

	@Test
	void testFunnel5() throws Exception {
		System.out.println("## testFunnel5");

		FunnelAnalysis fa = new FunnelAnalysis();
		fa.setSteps(prepareFunnel1to5(false));
		FunnelWindow funnelWindow = new FunnelWindow();
		funnelWindow.setUnit(FunnelWindowUnit.HOUR);
		funnelWindow.setNumeral(12);
		fa.setWindow(funnelWindow);
		fa.setMeasurement(FunnelMeasurement.PV);

		fa.setStartDate(LocalDate.of(2026, 2, 1));
		fa.setEndDate(LocalDate.of(2026, 2, 1));

		System.out.println("### 无维度");

		FunnelSql funnelSql = FunnelSqlBuilder.from(fa).build();
		String sql = funnelSql.assemble(false);
		System.out.println(replaceParams(sql));
//		System.out.println(funnelSql.assemble(true));

		System.out.println("### 单维度");

		ByField dim1 = new ByField();
		dim1.setField("eventfunnel98.$brand");
		dim1.setFieldType("String");
//		bf.setField("up_1");
//		bf.setFieldType("String");
		fa.setByFields(Arrays.asList(dim1));

		FunnelSql funnelSql1 = FunnelSqlBuilder.from(fa).build();
		System.out.println(replaceParams(funnelSql1.assemble(false)));
//		System.out.println(funnelSql1.assemble(true));

		System.out.println("### 双维度");

		ByField dim2 = new ByField();
		dim2.setField("eventfunnel97.$model");
		dim2.setFieldType("String");

		fa.setByFields(Arrays.asList(dim1, dim2));

		FunnelSql funnelSql2 = FunnelSqlBuilder.from(fa).build();
		System.out.println(replaceParams(funnelSql2.assemble(false)));
//		System.out.println(funnelSql2.assemble(true));

//		String filterJson = "{\"filters\":[{\"conditions\":[{\"field\":\"step1.$app_id\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"123\",\"455\",\"678\"]},{\"field\":\"$country\",\"dataType\":\"STRING\",\"function\":\"equal\",\"fieldType\":\"user_property\",\"params\":[\"444\"]}],\"relation\":\"and\"},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]}],\"relation\":\"or\"}";
//		Filter filter = mapper.readValue(filterJson, Filter.class);
//		fa.setFilter(filter);

		System.out.println("## testFunnel5");
		assertThat(true);
	}

	@Test
	void testFunnel10() throws Exception {
		System.out.println("## testFunnel10");
		
		List<FunnelLayer> steps = new ArrayList<>();
		steps.addAll(prepareFunnel1to5(false));
		steps.addAll(prepareFunnel6to10(false));

		FunnelAnalysis fa = new FunnelAnalysis();
		fa.setSteps(steps);
		FunnelWindow funnelWindow = new FunnelWindow();
		funnelWindow.setUnit(FunnelWindowUnit.HOUR);
		funnelWindow.setNumeral(12);
		fa.setWindow(funnelWindow);
		fa.setMeasurement(FunnelMeasurement.PV);

		fa.setStartDate(LocalDate.of(2026, 2, 1));
		fa.setEndDate(LocalDate.of(2026, 2, 1));

		System.out.println("### 无维度");

		FunnelSql funnelSql = FunnelSqlBuilder.from(fa).build();
		String sql = funnelSql.assemble(false);
		System.out.println(replaceParams(sql));
//		System.out.println(funnelSql.assemble(true));

		System.out.println("### 单维度");

		ByField dim1 = new ByField();
		dim1.setField("eventfunnel98.$brand");
		dim1.setFieldType("String");
//		bf.setField("up_1");
//		bf.setFieldType("String");
		fa.setByFields(Arrays.asList(dim1));

		FunnelSql funnelSql1 = FunnelSqlBuilder.from(fa).build();
		System.out.println(replaceParams(funnelSql1.assemble(false)));
//		System.out.println(funnelSql1.assemble(true));

		System.out.println("### 双维度");

		ByField dim2 = new ByField();
		dim2.setField("eventfunnel97.$model");
		dim2.setFieldType("String");

		fa.setByFields(Arrays.asList(dim1, dim2));

		FunnelSql funnelSql2 = FunnelSqlBuilder.from(fa).build();
		System.out.println(replaceParams(funnelSql2.assemble(false)));
//		System.out.println(funnelSql2.assemble(true));

//		String filterJson = "{\"filters\":[{\"conditions\":[{\"field\":\"step1.$app_id\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"123\",\"455\",\"678\"]},{\"field\":\"$country\",\"dataType\":\"STRING\",\"function\":\"equal\",\"fieldType\":\"user_property\",\"params\":[\"444\"]}],\"relation\":\"and\"},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]}],\"relation\":\"or\"}";
//		Filter filter = mapper.readValue(filterJson, Filter.class);
//		fa.setFilter(filter);

		System.out.println("## testFunnel10");
		assertThat(true);
	}

	@Test
	void testFunnel15() throws Exception {
		System.out.println("## testFunnel15");
		
		List<FunnelLayer> steps = new ArrayList<>();
		steps.addAll(prepareFunnel1to5(false));
		steps.addAll(prepareFunnel6to10(false));
		steps.addAll(prepareFunnel11to15(false));

		FunnelAnalysis fa = new FunnelAnalysis();
		fa.setSteps(steps);
		FunnelWindow funnelWindow = new FunnelWindow();
		funnelWindow.setUnit(FunnelWindowUnit.HOUR);
		funnelWindow.setNumeral(12);
		fa.setWindow(funnelWindow);
		fa.setMeasurement(FunnelMeasurement.PV);

		fa.setStartDate(LocalDate.of(2026, 2, 1));
		fa.setEndDate(LocalDate.of(2026, 2, 1));

		System.out.println("### 无维度");

		FunnelSql funnelSql = FunnelSqlBuilder.from(fa).build();
		String sql = funnelSql.assemble(false);
		System.out.println(replaceParams(sql));
//		System.out.println(funnelSql.assemble(true));

		System.out.println("### 单维度");

		ByField dim1 = new ByField();
		dim1.setField("eventfunnel98.$brand");
		dim1.setFieldType("String");
//		bf.setField("up_1");
//		bf.setFieldType("String");
		fa.setByFields(Arrays.asList(dim1));

		FunnelSql funnelSql1 = FunnelSqlBuilder.from(fa).build();
		System.out.println(replaceParams(funnelSql1.assemble(false)));
//		System.out.println(funnelSql1.assemble(true));

		System.out.println("### 双维度");

		ByField dim2 = new ByField();
		dim2.setField("eventfunnel97.$model");
		dim2.setFieldType("String");

		fa.setByFields(Arrays.asList(dim1, dim2));

		FunnelSql funnelSql2 = FunnelSqlBuilder.from(fa).build();
		System.out.println(replaceParams(funnelSql2.assemble(false)));
//		System.out.println(funnelSql2.assemble(true));

//		String filterJson = "{\"filters\":[{\"conditions\":[{\"field\":\"step1.$app_id\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"123\",\"455\",\"678\"]},{\"field\":\"$country\",\"dataType\":\"STRING\",\"function\":\"equal\",\"fieldType\":\"user_property\",\"params\":[\"444\"]}],\"relation\":\"and\"},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]},{\"conditions\":[{\"field\":\"step2.$model\",\"dataType\":\"STRING\",\"fieldType\":\"event_property\",\"function\":\"equal\",\"params\":[\"2123\"]}]}],\"relation\":\"or\"}";
//		Filter filter = mapper.readValue(filterJson, Filter.class);
//		fa.setFilter(filter);

		System.out.println("## testFunnel15");
		assertThat(true);
	}

	String replaceParams(String sql) {
		return sql.replace(":projectName", "'clklogapp'").replace(":afterDate", "'2026-02-01'")
				.replace(":beforeDateWithWindow", "'2026-02-01'").replace(":beforeDate", "'2026-02-01'");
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

	List<FunnelLayer> prepareFunnel1to5(boolean useRelative) {
		return Arrays.asList(prepareFunnel("eventfunnel98", useRelative), prepareFunnel("eventfunnel97", useRelative),
				prepareFunnel("eventfunnel96", useRelative), prepareFunnel("eventfunnel95", useRelative),
				prepareFunnel("eventfunnel94", useRelative));
	}

	List<FunnelLayer> prepareFunnel6to10(boolean useRelative) {
		return Arrays.asList(prepareFunnel("eventfunnel88", useRelative), prepareFunnel("eventfunnel87", useRelative),
				prepareFunnel("eventfunnel86", useRelative), prepareFunnel("eventfunnel85", useRelative),
				prepareFunnel("eventfunnel84", useRelative));
	}

	List<FunnelLayer> prepareFunnel11to15(boolean useRelative) {
		return Arrays.asList(prepareFunnel("eventfunnel78", useRelative), prepareFunnel("eventfunnel77", useRelative),
				prepareFunnel("eventfunnel76", useRelative), prepareFunnel("eventfunnel75", useRelative),
				prepareFunnel("eventfunnel74", useRelative));
	}

}
