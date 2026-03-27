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

import java.util.List;

import javax.annotation.Resource;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Sort.Order;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.ContextConfiguration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zcunsoft.clklog.UpsTgApp;
import com.zcunsoft.clklog.sql.models.Measure;
import com.zcunsoft.clklog.ups.models.rules.CustomTaggingLayer;
import com.zcunsoft.clklog.ups.services.IClickhouseService;
import com.zcunsoft.clklog.ups.sql.CustomTaggingSqlBuilder;
import com.zcunsoft.clklog.ups.sql.GroupPortraitMeasurementSqlBuilder;

@ContextConfiguration(classes = UpsTgApp.class)
@SpringBootTest
class ClickHouseTests {

	@Test
	void contextLoads() {
	}

	@Resource
	private NamedParameterJdbcTemplate clickHouseJdbcTemplate;

	@Resource
	private ObjectMapper mapper;

	@SuppressWarnings("unused")
	@Test
	void testQuery() throws Exception {
//		String formula = "[{\"rules\":{\"attribute\":{\"filters\":[{\"conditions\":[{\"field\":\"$first_browser_language\",\"dataType\":\"STRING\",\"fieldType\":\"user_property\",\"function\":\"equal\",\"params\":[\"zh-cn\"]}]}]},\"behavior\":{\"relation\":\"and\",\"measures\":[]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"首次中文\",\"isCollapse\":false},{\"rules\":{\"attribute\":{\"filters\":[{\"conditions\":[{\"field\":\"$first_browser_language\",\"dataType\":\"STRING\",\"fieldType\":\"user_property\",\"function\":\"equal\",\"params\":[\"en\"]}]}]},\"behavior\":{\"relation\":\"and\",\"measures\":[]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"首次en\"}]";
		String formula = "[{\"rules\":{\"attribute\":{\"filters\":[{\"conditions\":[{\"field\":\"$first_search_keyword\",\"dataType\":\"STRING\",\"fieldType\":\"user_property\",\"function\":\"equal\",\"params\":[\"1234\"]}]}]},\"behavior\":{\"relation\":\"and\",\"measures\":[{\"eventName\":\"$SignUp\",\"casList\":[\"general\"],\"aggregator\":\"general\",\"name\":\"$SignUp的总次数\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1,\"cascaderList\":[{\"value\":\"absolute_time\",\"label\":\"绝对时间\",\"children\":[{\"value\":\"time_scope\",\"label\":\"选择范围\"}]},{\"value\":\"relative_time\",\"label\":\"相对时间\",\"children\":[{\"value\":\"0day\",\"label\":\"当天\"},{\"value\":\"-1day\",\"label\":\"前1天\"},{\"value\":\"-3day\",\"label\":\"前3天\"},{\"value\":\"-7day\",\"label\":\"前7天\"},{\"value\":\"-14day\",\"label\":\"前14天\"},{\"value\":\"-30day\",\"label\":\"前30天\"},{\"value\":\"custom\",\"label\":\"自定义\"}]}]},\"function\":\"equal\",\"params\":[\"3\"],\"earlistTime\":\"-1day\",\"latestTime\":\"now\",\"filter\":{\"relation\":\"and\",\"filters\":[{\"conditions\":[{\"field\":\"$track_signup_original_id\",\"dataType\":\"STRING\",\"function\":\"equal\",\"fieldType\":\"event_property\",\"params\":[\"23123\"]}]},{\"conditions\":[{\"field\":\"$longitude\",\"dataType\":\"NUMBER\",\"function\":\"equal\",\"fieldType\":\"event_property\",\"params\":[\"3333\"]}]}]}},{\"eventName\":\"$WebPageLoad\",\"casList\":[\"$event_duration\",\"AVG\"],\"aggregator\":\"AVG\",\"name\":\"Web 页面加载时长的停留时长的均值\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1},\"function\":\"equal\",\"params\":[\"4\"],\"earlistTime\":\"-1day\",\"latestTime\":\"now\",\"filter\":{\"relation\":\"and\",\"filters\":[]},\"field\":\"$event_duration\",\"fieldType\":\"event_property\"}]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"层1\"}]";
		String formula3 = "[{\"rules\":{\"attribute\":{\"filters\":[{\"conditions\":[{\"field\":\"$first_search_keyword\",\"dataType\":\"STRING\",\"fieldType\":\"user_property\",\"function\":\"equal\",\"params\":[\"1234\"]}]}]},\"behavior\":{\"relation\":\"and\",\"measures\":[{\"eventName\":\"$SignUp\",\"casList\":[\"general\"],\"aggregator\":\"general\",\"name\":\"$SignUp的总次数\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1,\"cascaderList\":[{\"value\":\"absolute_time\",\"label\":\"绝对时间\",\"children\":[{\"value\":\"time_scope\",\"label\":\"选择范围\"}]},{\"value\":\"relative_time\",\"label\":\"相对时间\",\"children\":[{\"value\":\"0day\",\"label\":\"当天\"},{\"value\":\"-1day\",\"label\":\"前1天\"},{\"value\":\"-3day\",\"label\":\"前3天\"},{\"value\":\"-7day\",\"label\":\"前7天\"},{\"value\":\"-14day\",\"label\":\"前14天\"},{\"value\":\"-30day\",\"label\":\"前30天\"},{\"value\":\"custom\",\"label\":\"自定义\"}]}]},\"function\":\"equal\",\"params\":[\"3\"],\"earlistTime\":\"-1day\",\"latestTime\":\"now\",\"filter\":{\"relation\":\"and\",\"filters\":[{\"conditions\":[{\"field\":\"$track_signup_original_id\",\"dataType\":\"STRING\",\"function\":\"equal\",\"fieldType\":\"event_property\",\"params\":[\"23123\"]}]},{\"conditions\":[{\"field\":\"$longitude\",\"dataType\":\"NUMBER\",\"function\":\"equal\",\"fieldType\":\"event_property\",\"params\":[\"3333\"]}]}]}},{\"eventName\":\"$WebPageLoad\",\"casList\":[\"$event_duration\",\"AVG\"],\"aggregator\":\"AVG\",\"name\":\"Web 页面加载时长的停留时长的均值\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1},\"function\":\"equal\",\"params\":[\"4\"],\"earlistTime\":\"-1day\",\"latestTime\":\"now\",\"filter\":{\"relation\":\"and\",\"filters\":[]},\"field\":\"$event_duration\",\"fieldType\":\"event_property\"}]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"层1\"},{\"rules\":{\"attribute\":{\"filters\":[]},\"behavior\":{\"relation\":\"and\",\"measures\":[]},\"sequence\":{\"sequences\":[{\"steps\":[{\"eventName\":\"$AppStart\",\"name\":\"App 启动\",\"filter\":{\"relation\":\"and\",\"filters\":[{\"conditions\":[{\"field\":\"$app_version\",\"dataType\":\"STRING\",\"function\":\"equal\",\"fieldType\":\"event_property\",\"params\":[\"eee\"]}]},{\"conditions\":[{\"field\":\"$is_first_time\",\"dataType\":\"BOOL\",\"function\":\"isTrue\",\"fieldType\":\"event_property\",\"params\":[]}]}]}},{\"eventName\":\"$MPViewScreen\",\"name\":\"小程序页面浏览\",\"filter\":{\"relation\":\"and\",\"filters\":[]}},{\"eventName\":\"$WebPageLoad\",\"filter\":{\"relation\":\"and\",\"filters\":[]},\"customName\":\"Web 页面加载时长\",\"name\":\"Web 页面加载时长\"}],\"earlistTime\":\"-1day\",\"latestTime\":\"now\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1}},{\"steps\":[{\"eventName\":\"$WebPageLoad\",\"name\":\"Web 页面加载时长\",\"filter\":{\"relation\":\"and\",\"filters\":[]}},{\"eventName\":\"$MPViewScreen\",\"name\":\"小程序页面浏览\",\"filter\":{\"relation\":\"and\",\"filters\":[]}}],\"earlistTime\":\"-1day\",\"latestTime\":\"now\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1}}],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"\"}]";
		String formula2 = "[{\"rules\":{\"attribute\":{\"filters\":[{\"conditions\":[{\"field\":\"$first_search_keyword\",\"dataType\":\"STRING\",\"fieldType\":\"user_property\",\"function\":\"equal\",\"params\":[\"2333334\"]}]},{\"conditions\":[{\"field\":\"$first_channel_account_id\",\"dataType\":\"STRING\",\"fieldType\":\"user_property\",\"function\":\"equal\",\"params\":[\"32\"]}]}],\"relation\":\"and\"},\"behavior\":{\"relation\":\"and\",\"measures\":[{\"eventName\":\"$SignUp\",\"casList\":[\"general\"],\"aggregator\":\"general\",\"name\":\"$SignUp的总次数\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1,\"cascaderList\":[{\"value\":\"absolute_time\",\"label\":\"绝对时间\",\"children\":[{\"value\":\"time_scope\",\"label\":\"选择范围\"}]},{\"value\":\"relative_time\",\"label\":\"相对时间\",\"children\":[{\"value\":\"0day\",\"label\":\"当天\"},{\"value\":\"-1day\",\"label\":\"前1天\"},{\"value\":\"-3day\",\"label\":\"前3天\"},{\"value\":\"-7day\",\"label\":\"前7天\"},{\"value\":\"-14day\",\"label\":\"前14天\"},{\"value\":\"-30day\",\"label\":\"前30天\"},{\"value\":\"custom\",\"label\":\"自定义\"}]}]},\"function\":\"equal\",\"params\":[1],\"earlistTime\":\"-1day\",\"latestTime\":\"now\",\"filter\":{\"relation\":\"and\",\"filters\":[{\"conditions\":[{\"field\":\"user_tag_clklog_ceshido\",\"dataType\":\"STRING\",\"function\":\"equal\",\"fieldType\":\"user_tag\",\"params\":[\"ew\"]}]}]}}]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"\"}]";
		String multiLayers = "[{\"rules\":{\"attribute\":{\"filters\":[]},\"behavior\":{\"relation\":\"and\",\"measures\":[{\"eventName\":\"PaySuccess\",\"casList\":[\"general\"],\"aggregator\":\"general\",\"name\":\"服务购买成功的总次数\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-365day~-1day\"],\"timeScope\":[\"relative_time\",\"-365day~-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":365,\"endNum\":1,\"cascaderList\":[{\"value\":\"absolute_time\",\"label\":\"绝对时间\",\"children\":[{\"value\":\"time_scope\",\"label\":\"选择范围\"}]},{\"value\":\"relative_time\",\"label\":\"相对时间\",\"children\":[{\"value\":\"0day\",\"label\":\"当天\"},{\"value\":\"-1day\",\"label\":\"前1天\"},{\"value\":\"-3day\",\"label\":\"前3天\"},{\"value\":\"-7day\",\"label\":\"前7天\"},{\"value\":\"-14day\",\"label\":\"前14天\"},{\"value\":\"-30day\",\"label\":\"前30天\"},{\"value\":\"custom\",\"label\":\"自定义\"},{\"label\":\"前365天到前1天\",\"value\":\"-365day~-1day\",\"custom\":true},{\"label\":\"前180天到前1天\",\"value\":\"-180day~-1day\",\"custom\":true}]}]},\"function\":\"greater\",\"params\":[\"12\"],\"earlistTime\":\"-365day\",\"latestTime\":\"-1day\",\"filter\":{\"filters\":[]}}]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"大于12次\",\"isCollapse\":false},{\"rules\":{\"attribute\":{\"filters\":[]},\"behavior\":{\"relation\":\"and\",\"measures\":[{\"eventName\":\"PaySuccess\",\"casList\":[\"general\"],\"aggregator\":\"general\",\"name\":\"服务购买成功的总次数\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-365day~-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1},\"function\":\"between\",\"params\":[\"6\",\"12\"],\"earlistTime\":\"-365day\",\"latestTime\":\"-1day\",\"filter\":{\"filters\":[]}}]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"6到12次\"},{\"rules\":{\"attribute\":{\"filters\":[]},\"behavior\":{\"relation\":\"and\",\"measures\":[{\"eventName\":\"PaySuccess\",\"casList\":[\"general\"],\"aggregator\":\"general\",\"name\":\"服务购买成功的总次数\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-365day~-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1},\"function\":\"between\",\"params\":[\"3\",\"5\"],\"earlistTime\":\"-365day\",\"latestTime\":\"-1day\",\"filter\":{\"filters\":[]}}]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"3到5次\"},{\"rules\":{\"attribute\":{\"filters\":[]},\"behavior\":{\"relation\":\"and\",\"measures\":[{\"eventName\":\"PaySuccess\",\"casList\":[\"general\"],\"aggregator\":\"general\",\"name\":\"服务购买成功的总次数\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-365day~-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1},\"function\":\"less\",\"params\":[\"3\"],\"earlistTime\":\"-365day\",\"latestTime\":\"-1day\",\"filter\":{\"relation\":\"and\",\"filters\":[]}}]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"3次以下\"}]";
		List<CustomTaggingLayer> layers = mapper.readValue(multiLayers, new TypeReference<List<CustomTaggingLayer>>() {
		});

//		GroupingLayerSql layerSql = GroupingLayerSqlBuilder.from(layers.get(0), 0).build();
//		System.out.println(mapper.writeValueAsString(layerSql));
		System.out.println(CustomTaggingSqlBuilder.from(layers).buildSummerizeSql());
		System.out.println(CustomTaggingSqlBuilder.from(layers).exclusive().buildSummerizeSql());
		assertThat(true);
	}

	@Resource
	private IClickhouseService clickhouseService;

	@Test
	void testCountUser() throws Exception {
		System.out.println(clickhouseService.countUser("hqq"));
		assertThat(true);
	}

	@Test
	void testGPMeasurement() throws Exception {
//		String formula = "[{\"rules\":{\"attribute\":{\"filters\":[{\"conditions\":[{\"field\":\"$first_browser_language\",\"dataType\":\"STRING\",\"fieldType\":\"user_property\",\"function\":\"equal\",\"params\":[\"zh-cn\"]}]}]},\"behavior\":{\"relation\":\"and\",\"measures\":[]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"首次中文\",\"isCollapse\":false},{\"rules\":{\"attribute\":{\"filters\":[{\"conditions\":[{\"field\":\"$first_browser_language\",\"dataType\":\"STRING\",\"fieldType\":\"user_property\",\"function\":\"equal\",\"params\":[\"en\"]}]}]},\"behavior\":{\"relation\":\"and\",\"measures\":[]},\"sequence\":{\"sequences\":[],\"relation\":\"and\"}},\"relation\":\"and\",\"name\":\"首次en\"}]";
		String formula = "[{\"fieldType\":\"user_property\",\"dataType\":\"STRING\",\"field\":\"$first_browser_language\",\"displayName\":\"浏览器语言\",\"function\":\"equal\"},{\"fieldType\":\"user_property\",\"dataType\":\"STRING\",\"field\":\"$first_browser_language\",\"displayName\":\"浏览器语言\",\"function\":\"equal\"},{\"fieldType\":\"user_property\",\"dataType\":\"STRING\",\"field\":\"registerChannel\",\"displayName\":\"创建渠道\",\"function\":\"equal\"}]";
		List<Measure> layers = mapper.readValue(formula, new TypeReference<List<Measure>>() {
		});

//		GroupingLayerSql layerSql = GroupingLayerSqlBuilder.from(layers.get(0), 0).build();
//		System.out.println(mapper.writeValueAsString(layerSql));
		System.out.println(GroupPortraitMeasurementSqlBuilder.from("portraitName").measure(layers.get(0))
				.orderBy(Order.desc("total")).build().getSql());

		formula = "[{\"fieldType\":\"event_property\",\"eventName\":\"$WebStay\",\"casList\":[\"distribution\"],\"aggregator\":\"distribution\",\"name\":\"Web 视区停留的分布天数\",\"echoObj\":{\"lastRelativeTime\":[\"relative_time\",\"-1day\"],\"timeScope\":[\"relative_time\",\"-365day~-1day\"],\"lastAbsoluteTime\":[],\"datePicker\":[],\"startNum\":1,\"endNum\":1},\"earlistTime\":\"-365day\",\"latestTime\":\"-1day\",\"filter\":{\"relation\":\"and\",\"filters\":[]}}]";
		layers = mapper.readValue(formula, new TypeReference<List<Measure>>() {
		});
		System.out.println(
				GroupPortraitMeasurementSqlBuilder.from("portraitName").measure(layers.get(0)).build().getSql());

		System.out.println(mapper.writeValueAsString(Order.desc("total")));
		assertThat(true);
	}

}
