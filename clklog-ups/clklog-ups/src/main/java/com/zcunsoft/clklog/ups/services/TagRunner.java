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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.PreparedStatementCallback;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.ups.dto.EstimateResult;
import com.zcunsoft.clklog.ups.dto.GroupPortraitFormula;
import com.zcunsoft.clklog.ups.models.enums.TagRuleType;
import com.zcunsoft.clklog.ups.models.enums.TagRuleType.TagGroup;
import com.zcunsoft.clklog.ups.sql.GroupPortraitMeasurementSqlBuilder;
import com.zcunsoft.clklog.ups.sql.TaggingSqlBuilder;
import com.zcunsoft.clklog.ups.sql.TaggingSqlDirector;
import com.zcunsoft.clklog.ups.sql.dto.SqlPack;

import lombok.extern.slf4j.Slf4j;

/**
 * 标签执行服务
 * 
 * @author cheng
 *
 */
@Slf4j
@Service
public class TagRunner {

	private final NamedParameterJdbcTemplate clickHouseJdbcTemplate;
	private final ObjectMapper mapper;
	private final TaggingSqlDirector taggingSqlDirector;
	private final EventStorage eventStorage;

	public TagRunner(NamedParameterJdbcTemplate clickHouseJdbcTemplate, TaggingSqlDirector taggingSqlDirector,
			EventStorage eventStorage, ObjectMapper mapper) {
		this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
		this.mapper = mapper;
		this.taggingSqlDirector = taggingSqlDirector;
		this.eventStorage = eventStorage;
		// TODO: jdbctemplate timeout
	}

	/**
	 * 执行打标任务
	 * 
	 * @param projectName     项目名称
	 * @param formula         规则json
	 * @param tagRuleType     打标规则类型
	 * @param tagName         标签名称
	 * @param tagHistoryTable 标签历史表
	 * @return 更新记录数
	 * @throws JsonProcessingException
	 */
	public Long tagBy(String projectName, String formula, String tagRuleType, String tagName, String tagHistoryTable)
			throws JsonProcessingException {
		if (!StringUtils.hasText(projectName) || !StringUtils.hasText(tagHistoryTable) || !StringUtils.hasText(formula)
				|| !StringUtils.hasText(tagRuleType)) {
			throw new IllegalArgumentException("标签定义缺少表名/项目名称/标签规则");
		}
		TagRuleType trt;
		if ((trt = TagRuleType.valueOf(TagRuleType.class, tagRuleType)) == null) {
			throw new IllegalArgumentException("标签类型错误");
		}
		TaggingSqlBuilder tsb = taggingSqlDirector.init(trt, formula);
		if (tsb == null) {
			throw new IllegalArgumentException("规则尚未实现");
		}

		// 删除标签汇总表当前分区
		Integer result = clickHouseJdbcTemplate.execute(dropPartitionSql(trt.getGroup(), tagHistoryTable),
				new PreparedStatementCallback<Integer>() {
					@Override
					public Integer doInPreparedStatement(PreparedStatement pstmt)
							throws SQLException, DataAccessException {
						pstmt.execute();
						ResultSet rs = pstmt.getResultSet();
						return 0;
					}
				});

		if (TagGroup.群画像.equals(trt.getGroup())) {
			return doGrouping(projectName, tsb, tagHistoryTable);
		} else {
			return doTagging(projectName, tsb, tagHistoryTable);
		}
	}

	private Long doTagging(String projectName, TaggingSqlBuilder tsb, String tagHistoryTable) {
		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("projectName", projectName);
		String sql = String.format("INSERT INTO %s (tag_name,user_id, value_type, %s, update_time) %s",
				SqlConsts.TB_USER_TAGS, tsb.getValueField(), tsb.markAs(tagHistoryTable).buildCollectionSql());
		sql = eventStorage.bind(sql, projectName);
		// 保存汇总表
		log.info("tagging:{}:{}", sql, clickHouseJdbcTemplate.update(sql, paramMap));

		// TODO: 可以删除？
		String countSql = SelectBuilder.from(new Table(SqlConsts.TB_USER_TAGS))
				.and("tag_name='" + tagHistoryTable + "'").select("count(1)", "total").build();
		Long saveCount = mapCount(clickHouseJdbcTemplate.queryForList(countSql, paramMap));
		log.info("updated:{}", saveCount);

		String cloneSql = SelectBuilder.from(new Table(SqlConsts.TB_USER_TAGS))
				.and("tag_name='" + tagHistoryTable + "'").select("now()").select("user_id").select("now()")
				.select(tsb.getValueField()).build();

		cloneSql = "INSERT INTO " + tagHistoryTable + " (stat_date,user_id,update_time,value) " + cloneSql;
		log.info("cloning:{}", cloneSql);
		// 根据汇总表插入历史表
		int result = clickHouseJdbcTemplate.update(cloneSql, paramMap);
		log.info(result + "");
		return saveCount;
	}

	private Long doGrouping(String projectName, TaggingSqlBuilder tsb, String tagHistoryTable) {
		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("projectName", projectName);
		String sql = "INSERT INTO " + SqlConsts.TB_USER_PORTRAITS
				+ " (portrait_name, user_id, value_type, group_name, update_time) "
				+ tsb.markAs(tagHistoryTable).buildCollectionSql();
		sql = eventStorage.bind(sql, projectName);
		// 保存汇总表
		log.info("tagging:{}:{}", sql, clickHouseJdbcTemplate.update(sql, paramMap));

		String countSql = SelectBuilder.from(new Table(SqlConsts.TB_USER_PORTRAITS))
				.and("portrait_name='" + tagHistoryTable + "'").select("count(1)", "total").build();
		Long saveCount = mapCount(clickHouseJdbcTemplate.queryForList(countSql, paramMap));
		log.info("updated:{}", saveCount);

		return saveCount;
	}

	/**
	 * 估算标签/群人数
	 * 
	 * @param projectName 项目名称
	 * @param formula     规则json
	 * @param tagRuleType 打标规则类型
	 * @return 估算结果
	 * @throws JsonProcessingException
	 */
	public List<EstimateResult> summerize(String projectName, String formula, String tagRuleType)
			throws JsonProcessingException {
		if (!StringUtils.hasText(projectName) || !StringUtils.hasText(formula) || !StringUtils.hasText(tagRuleType)) {
			throw new IllegalArgumentException("标签定义缺少项目名称/标签规则");
		}
		TagRuleType trt;
		if ((trt = TagRuleType.valueOf(TagRuleType.class, tagRuleType)) == null) {
			throw new IllegalArgumentException("标签类型错误");
		}
		TaggingSqlBuilder tsb = taggingSqlDirector.init(trt, formula);
		if (tsb == null) {
			return new ArrayList<>();
		}
		MapSqlParameterSource paramMap = new MapSqlParameterSource();
		paramMap.addValue("projectName", projectName);
		String sql = tsb.buildSummerizeSql();
		sql = eventStorage.bind(sql, projectName);
		log.info("summerize:{}", sql);
		List<Map<String, Object>> result = clickHouseJdbcTemplate.queryForList(sql, paramMap);
		System.out.println(mapper.writeValueAsString(result));
		return EstimateResult.map(result, trt.getGroup());
	}

	/**
	 * 查询群画像指标
	 * <p>
	 * 当前仅支持首层维度
	 * 
	 * @param projectName  项目名称
	 * @param portraitName 画像名称
	 * @param formula      维度json
	 * @return 统计结果
	 * @throws JsonProcessingException
	 */
//	@Cacheable(value = CacheConfiguration.DEFAULT_CACHE, key = "{ #root.methodName, #projectName, #portraitName, #formula }")
	public List<Map<String, Object>> queryDistribution(String projectName, String portraitName,
			GroupPortraitFormula formula) throws JsonProcessingException {
		if (!StringUtils.hasText(projectName) || formula == null || !StringUtils.hasText(portraitName)) {
			throw new IllegalArgumentException("标签定义缺少项目名称/标签规则");
		}
		if (formula.getMeasures().size() == 0) {
			throw new IllegalArgumentException("标签规则解析错误");
		}
		GroupPortraitMeasurementSqlBuilder builder = GroupPortraitMeasurementSqlBuilder.from(portraitName)
				.measure(formula.getMeasures().get(0)).takes(formula.getTakes());
		if (formula.getSort().size() > 0) {
			builder.orderBy(formula.getSort().get(0));
		}
		SqlPack measureSql = builder.build();
		measureSql.setSql(eventStorage.bind(measureSql.getSql(), projectName));
		log.info("distribution:{}", measureSql.getSql());
		measureSql.getParamMap().addValue("projectName", projectName);
		List<Map<String, Object>> result = clickHouseJdbcTemplate.queryForList(measureSql.getSql(),
				measureSql.getParamMap());
		System.out.println(mapper.writeValueAsString(result));
		return result;
	}

	private Long mapCount(List<Map<String, Object>> resultSet) {
		if (!CollectionUtils.isEmpty(resultSet)) {
			Map<String, Object> line = resultSet.get(0);
			if (line.containsKey("total")) {
				return Long.valueOf("" + line.get("total"));
			}
		}
		return 0l;
	}

	private String dropPartitionSql(TagGroup group, String partition) {
		// TODO: 适配clickhouse集群
		return String.format("ALTER TABLE %s DROP PARTITION '%s'",
				TagGroup.群画像.equals(group) ? SqlConsts.TB_USER_PORTRAITS : SqlConsts.TB_USER_TAGS, partition);
	}

}
