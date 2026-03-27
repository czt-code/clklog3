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

package com.zcunsoft.clklog.ups.services;

import com.zcunsoft.clklog.common.utils.DateUtils;
import com.zcunsoft.clklog.common.utils.StringUtils;

import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.ups.cfg.CacheConfiguration;
import com.zcunsoft.clklog.ups.dto.*;
import com.zcunsoft.clklog.ups.models.request.UserTagAndValueQueryModel;
import com.zcunsoft.clklog.ups.models.request.UserTagHistoryQueryModel;
import com.zcunsoft.clklog.ups.models.request.UserTagHistoryQueryPageModel;
import com.zcunsoft.clklog.ups.models.enums.TagRuleType.TagGroup;
import com.zcunsoft.clklog.ups.models.request.UserInfoPageQueryModel;
import com.zcunsoft.clklog.ups.util.ValueTypeMapDBTypeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(value = "clickhouseTransactionManager")
public class ClickhouseServiceImpl implements IClickhouseService {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final ICodeService codeService;
	private final NamedParameterJdbcTemplate clickHouseJdbcTemplate;
	private final EventStorage eventStorage;

	public ClickhouseServiceImpl(ICodeService codeService, EventStorage eventStorage,
			NamedParameterJdbcTemplate clickHouseJdbcTemplate) {
		this.codeService = codeService;
		this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
		this.eventStorage = eventStorage;
	}

	@Override
	public ListWithTotalCount<UserInfoHistoryDTO> getHistoryDataPageList(String tableName,
			UserTagHistoryQueryPageModel queryReq) {
		ListWithTotalCount<UserInfoHistoryDTO> list = null;
		StringBuilder queryBuilder = new StringBuilder(
				"select if(g.login_id=g.anonymous_id,null,g.login_id) as login_id,t.user_id,t.value,t.update_time as baseTime from ");
		StringBuilder countBuilder = new StringBuilder("select count(*) from ");
		queryBuilder.append(tableName)
				.append(" as t left join " + EventStorage.PLACEHOLDER_LOG_USER + " as g on t.user_id=g.user_id ");
		countBuilder.append(tableName)
				.append(" as t left join " + EventStorage.PLACEHOLDER_LOG_USER + " as g on t.user_id=g.user_id ");

		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		List<String> whereBuilder = new ArrayList<>();
		if (queryReq.getStartTime() != null) {
			whereBuilder.add(" t.stat_date >=:startTime ");
			paramMap.addValue("startTime", DateUtils.dateTime(queryReq.getStartTime()));
		}
		if (queryReq.getEndTime() != null) {
			whereBuilder.add(" t.stat_date <=:endTime ");
			paramMap.addValue("endTime", DateUtils.dateTime(queryReq.getEndTime()));
		}
		if (StringUtils.isNotBlank(queryReq.getUserId())) {
			whereBuilder.add(" (t.user_id=:userId or g.login_id=:userId) ");
			paramMap.addValue("userId", queryReq.getUserId());
		}
		if (!whereBuilder.isEmpty()) {
			queryBuilder.append(" where ").append(String.join(" and ", whereBuilder));
			countBuilder.append(" where ").append(String.join(" and ", whereBuilder));
		}
		int page = queryReq.getPageIndex() - 1;
		if (page < 0) {
			page = 0;
		}
		queryBuilder.append(" order by g.login_id desc,t.update_time desc limit ").append(page * queryReq.getPageSize())
				.append(",").append(queryReq.getPageSize());

//        System.out.println(countBuilder.toString());
//        System.out.println(queryBuilder.toString());

		Integer total = clickHouseJdbcTemplate.queryForObject(
				eventStorage.bind(countBuilder.toString(), queryReq.getProjectName()), paramMap, Integer.class);
		if (total == null || total == 0L) {
			list = new ListWithTotalCount<UserInfoHistoryDTO>(null, (int) 0);
			return list;
		}

		List<UserInfoHistoryDTO> tagOssList = clickHouseJdbcTemplate.query(
				eventStorage.bind(queryBuilder.toString(), queryReq.getProjectName()), paramMap,
				new BeanPropertyRowMapper<UserInfoHistoryDTO>(UserInfoHistoryDTO.class));

		list = new ListWithTotalCount<UserInfoHistoryDTO>(tagOssList, total);
		return list;
	}

	@Override
	public List<Map<String, Object>> getHistoryDataByDay(String tableName, UserTagHistoryQueryModel queryReq) {
		StringBuilder queryBuilder = new StringBuilder(
				"SELECT" + "  stat_date AS day,value,COUNT(user_id) as count " + " FROM ");
		queryBuilder.append(tableName);

		StringBuilder valueBuilder = new StringBuilder("SELECT DISTINCT value FROM ");
		valueBuilder.append(tableName);

		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		List<String> whereBuilder = new ArrayList<>();
		if (queryReq.getStartTime() != null) {
			whereBuilder.add(" stat_date >=:startTime ");
			paramMap.addValue("startTime", DateUtils.dateTime(queryReq.getStartTime()));
		}
		if (queryReq.getEndTime() != null) {
			whereBuilder.add(" stat_date <=:endTime ");
			paramMap.addValue("endTime", DateUtils.dateTime(queryReq.getEndTime()));
		}

		if (!whereBuilder.isEmpty()) {
			queryBuilder.append(" where ").append(String.join(" and ", whereBuilder));
			valueBuilder.append(" where ").append(String.join(" and ", whereBuilder));
		}

		queryBuilder.append(" GROUP BY day,value ORDER BY day ASC");

		List<UserTagHisGroupByDayDTO> tagOssList = clickHouseJdbcTemplate.query(queryBuilder.toString(), paramMap,
				new BeanPropertyRowMapper<UserTagHisGroupByDayDTO>(UserTagHisGroupByDayDTO.class));
		if (tagOssList != null && !tagOssList.isEmpty()) {
			List<String> tagSet = clickHouseJdbcTemplate.queryForList(valueBuilder.toString(), paramMap, String.class);
			Map<String, Map<String, Object>> dayDTOMap = new HashMap<>();
			for (UserTagHisGroupByDayDTO item : tagOssList) {
				if (dayDTOMap.get(item.getDay()) == null) {
					Map<String, Object> hashMap = new HashMap<>();
					hashMap.put("day", item.getDay());
					dayDTOMap.put(item.getDay(), hashMap);
				}
				dayDTOMap.get(item.getDay()).put(item.getValue(), item.getCount());
			}

			String startStr = DateUtils.dateTime(queryReq.getStartTime());
			Date start = DateUtils.parseDate(startStr);
			String endStr = DateUtils.dateTime(queryReq.getEndTime());
			Date end = DateUtils.parseDate(endStr);

			Calendar instance = Calendar.getInstance();
			instance.setTime(start);

			while (instance.getTimeInMillis() <= end.getTime()) {
				String day = DateUtils.dateTime(instance.getTime());
				if (!dayDTOMap.containsKey(day)) {
					Map<String, Object> hashMap = new HashMap<>();
					hashMap.put("day", day);
					dayDTOMap.put(day, hashMap);
					for (String tag : tagSet) {
						hashMap.put(tag, 0);
					}
				} else {
					Map<String, Object> hashMap = dayDTOMap.get(day);
					for (String tag : tagSet) {
						if (!hashMap.containsKey(tag)) {
							hashMap.put(tag, 0);
						}
					}
				}
				instance.add(Calendar.DAY_OF_YEAR, 1);
			}
			List<Map<String, Object>> list = dayDTOMap.values().stream()
					.sorted(Comparator.comparing(map -> (String) map.get("day"))).collect(Collectors.toList());
			return list;
		}
		return null;
	}

	@Override
	public List<UserDistributeStatsDTO> getUserDistributeStats(String tableName, String valueType) {
		StringBuilder queryBuilder = new StringBuilder("SELECT count(DISTINCT user_id) as value,");
		if (ValueTypeMapDBTypeUtil.isString(valueType)) {
			queryBuilder.append("value_string");
		} else if (ValueTypeMapDBTypeUtil.isNumber(valueType)) {
			queryBuilder.append("value_number");
		} else if (ValueTypeMapDBTypeUtil.isDateTime(valueType)) {
			queryBuilder.append("value_datetime");
		} else if (ValueTypeMapDBTypeUtil.isBoolean(valueType)) {
			queryBuilder.append("value_bool");
		}
		queryBuilder.append(" as name from user_tags where tag_name=:tagName group by name");
		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("tagName", tableName.trim());
		List<UserDistributeStatsDTO> tagOssList = clickHouseJdbcTemplate.query(queryBuilder.toString(), paramMap,
				new BeanPropertyRowMapper<UserDistributeStatsDTO>(UserDistributeStatsDTO.class));

		return tagOssList;
	}

	@Override
	public ListWithTotalCount<UserInfoHistoryDTO> getUserPageList(String tableName, String valueType,
			UserInfoPageQueryModel queryReq) {

		ListWithTotalCount<UserInfoHistoryDTO> list = null;

		StringBuilder queryBuilder = new StringBuilder(
				"SELECT if(g.login_id=g.anonymous_id,null,g.login_id) as login_id,t.user_id");
		StringBuilder countBuilder = new StringBuilder("select count(*) from user_tags as t ");

		if (ValueTypeMapDBTypeUtil.isString(valueType)) {
			queryBuilder.append(",t.value_string as value");
		} else if (ValueTypeMapDBTypeUtil.isNumber(valueType)) {
			queryBuilder.append(",t.value_number as value");
		} else if (ValueTypeMapDBTypeUtil.isDateTime(valueType)) {
			queryBuilder.append(",t.value_datetime as value");
		} else if (ValueTypeMapDBTypeUtil.isBoolean(valueType)) {
			queryBuilder.append(",t.value_bool as value");
		}
		queryBuilder.append(",t.update_time as baseTime from user_tags as t ");
		queryBuilder.append(" left join " + EventStorage.PLACEHOLDER_LOG_USER
				+ " as g on t.user_id=g.user_id where t.tag_name=:tagName");
		countBuilder.append(" left join " + EventStorage.PLACEHOLDER_LOG_USER
				+ " as g on t.user_id=g.user_id where t.tag_name=:tagName");

		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("tagName", tableName.trim());

		if (StringUtils.isNotBlank(queryReq.getUserId())) {
			queryBuilder.append(" and (t.user_id=:userId or g.login_id=:userId) ");
			countBuilder.append(" and (t.user_id=:userId or g.login_id=:userId) ");
			paramMap.addValue("userId", queryReq.getUserId());
		}

		int page = queryReq.getPageIndex() - 1;
		if (page < 0) {
			page = 0;
		}
		queryBuilder.append(" order by g.login_id desc,t.update_time desc limit ").append(page * queryReq.getPageSize())
				.append(",").append(queryReq.getPageSize());

//        System.out.println(countBuilder.toString());
//        System.out.println(queryBuilder.toString());

		Integer total = clickHouseJdbcTemplate.queryForObject(
				eventStorage.bind(countBuilder.toString(), queryReq.getProjectName()), paramMap, Integer.class);
		if (total == null || total == 0L) {
			list = new ListWithTotalCount<UserInfoHistoryDTO>(null, (int) 0);
			return list;
		}

		List<UserInfoHistoryDTO> tagOssList = clickHouseJdbcTemplate.query(
				eventStorage.bind(queryBuilder.toString(), queryReq.getProjectName()), paramMap,
				new BeanPropertyRowMapper<UserInfoHistoryDTO>(UserInfoHistoryDTO.class));

		list = new ListWithTotalCount<UserInfoHistoryDTO>(tagOssList, total);

		return list;
	}

	@Override
	public List<UserPortraitTagAndValueDTO> getUserPortraitTagAndValue(UserTagAndValueQueryModel model) {
		StringBuilder queryBuilder = new StringBuilder(
				"SELECT tag_name,value_type,value_string,value_number,value_datetime,value_bool from user_tags where user_id=:userId ");
		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("userId", model.getUserId());
		if (StringUtils.equals(model.getType(), "tag")) {
			queryBuilder.append(" and tag_name like ").append(ValueTypeMapDBTypeUtil.USER_TAG).append("%");
		} else if (StringUtils.equals(model.getType(), "group")) {
			queryBuilder.append(" and tag_name like ").append(ValueTypeMapDBTypeUtil.USER_GROUP).append("%");
		}
		queryBuilder.append(" order by tag_name");
		List<UserPortraitTagAndValueDTO> tagOssList = clickHouseJdbcTemplate.query(queryBuilder.toString(), paramMap,
				new BeanPropertyRowMapper<UserPortraitTagAndValueDTO>(UserPortraitTagAndValueDTO.class));
		return tagOssList;
	}

	@Override
	@Cacheable(value = CacheConfiguration.DEFAULT_CACHE, key = "'user_count_'.concat(#projectName)")
	public LongWrapper countUser(String projectName) {
		String countSql = SelectBuilder.from(new Table(EventStorage.PLACEHOLDER_LOG_USER, SqlConsts.TB_LOG_USER))
				.and("project_name = :projectName").select("countDistinct(user_id)").build();
		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("projectName", projectName);
		return new LongWrapper(
				clickHouseJdbcTemplate.queryForObject(eventStorage.bind(countSql, projectName), paramMap, Long.class));
	}

	@Override
	public List<EstimateResult> queryUserGroupPortraitComparison(String portraitName) {
		String reportSql = SelectBuilder.from(new Table(SqlConsts.TB_USER_PORTRAITS))
				.and("portrait_name = :portraitName").groupBy("group_name").select("group_name", "name")
				.select("count(1)", "total").build();
		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("portraitName", portraitName);
		List<Map<String, Object>> result = clickHouseJdbcTemplate.queryForList(reportSql, paramMap);
		return EstimateResult.map(result, TagGroup.群画像);
	}

}
