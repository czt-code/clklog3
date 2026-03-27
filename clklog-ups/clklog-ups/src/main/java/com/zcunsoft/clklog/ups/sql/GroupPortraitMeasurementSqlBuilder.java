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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Sort.Order;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.builder.JoinBuilder;
import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.builder.models.Join;
import com.zcunsoft.clklog.sql.builder.models.JoinCondition;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.FieldType;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.models.Measure;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.sql.utils.SqlFragments;
import com.zcunsoft.clklog.ups.models.enums.DistributionSort;
import com.zcunsoft.clklog.ups.sql.dto.SqlPack;

/**
 * 群画像统计sql构建器
 * 
 * @author cheng
 *
 */
public class GroupPortraitMeasurementSqlBuilder {

	private static final String PORTRAIT_ALIAS = "up";
	private static final String GROUP_NAME = "group_name";
	private static final String PORTRAIT_NAME_PARAM = "portraitName";
	private final SelectBuilder sb;
	private final AtomicInteger joinCounter = new AtomicInteger(0);
	private final List<String> dimisions = new ArrayList<>();
	private final MapSqlParameterSource paramMap = new MapSqlParameterSource();
	private int takes = 10;
	private Order order = Order.desc("total");

	/**
	 * 构造器
	 * 
	 * @param layers 用户分层模型
	 */
	private GroupPortraitMeasurementSqlBuilder(String portraitName) {
		paramMap.addValue(PORTRAIT_NAME_PARAM, portraitName);
		this.sb = SelectBuilder.from(new Table(SqlConsts.TB_USER_PORTRAITS, PORTRAIT_ALIAS))
				.and(PORTRAIT_ALIAS + ".portrait_name=:" + PORTRAIT_NAME_PARAM).select(GROUP_NAME);
	}

	public static GroupPortraitMeasurementSqlBuilder from(String portraitName) {
		return new GroupPortraitMeasurementSqlBuilder(portraitName);
	}

	/**
	 * 设置统计规则
	 * 
	 * @param measure
	 * @return
	 */
	public GroupPortraitMeasurementSqlBuilder measure(Measure measure) {
		if (StringUtils.hasLength(measure.getEventName())) {
			measureEventProperty(measure);
		} else {
			FieldType fieldType = FieldType.parse(measure.getFieldType());
			if (fieldType == null) {
				throw new IllegalArgumentException("聚合属性类型错误");
			}
			if (FieldType.User.equals(fieldType)) {
				measureUserProperty(measure.getField(), measure.getType());
			} else {
				measureUserTag(measure.getField());
			}
		}
		return this;
	}

	/**
	 * 设置排序
	 * 
	 * @param order
	 * @return
	 */
	public GroupPortraitMeasurementSqlBuilder orderBy(Order order) {
		DistributionSort distributionSort = DistributionSort.fromString(order.getProperty());
		this.order = order.isAscending() ? Order.asc(distributionSort.getColumn())
				: Order.desc(distributionSort.getColumn());
		return this;
	}

	/**
	 * 设置最大返回行数
	 * 
	 * @param takes
	 * @return
	 */
	public GroupPortraitMeasurementSqlBuilder takes(int takes) {
		if (takes > 0 && takes <= 100) {
			this.takes = takes;
		}
		return this;
	}

	/**
	 * 组装用户属性关联
	 * 
	 * @param field    属性名称
	 * @param dataType 数据类型
	 */
	private void measureUserProperty(String field, String dataType) {
		int mId = joinCounter.getAndIncrement();
		String rightAlias = "t" + mId;
		String dimisionAlias = "d" + mId;
		Join join = JoinBuilder.from(new Table(SqlConsts.TB_USER_PORTRAITS, PORTRAIT_ALIAS))
				.leftJoin(new Table(EventStorage.PLACEHOLDER_LOG_USER, rightAlias))
				.on(JoinCondition.equals(SqlFragments.column(SqlConsts.COL_USER_ID, PORTRAIT_ALIAS),
						SqlFragments.column(SqlConsts.COL_USER_ID, rightAlias)))
				.build();
		sb.join(join).and(rightAlias + ".project_name = :projectName")
				.select(EventStorage.userProperty(field, dataType, rightAlias), dimisionAlias);
		dimisions.add(dimisionAlias);
	}

	/**
	 * 组装用户标签关联
	 * 
	 * @param tagName 标签名称
	 */
	private void measureUserTag(String tagName) {
		int mId = joinCounter.getAndIncrement();
		String rightAlias = "t" + mId;
		String dimisionAlias = "d" + mId;
		Join join = JoinBuilder.from(new Table(SqlConsts.TB_USER_PORTRAITS, PORTRAIT_ALIAS))
				.leftJoin(new Table(SqlConsts.TB_USER_TAGS, rightAlias))
				.on(JoinCondition.equals(SqlFragments.column(SqlConsts.COL_USER_ID, PORTRAIT_ALIAS),
						SqlFragments.column(SqlConsts.COL_USER_ID, rightAlias)))
				.build();
		String paramName = "tagName" + dimisionAlias;
		paramMap.addValue(paramName, tagName);
		sb.join(join).and(rightAlias + ".tag_name=:" + paramName)
				.select(SqlFragments.column("value_string", rightAlias), dimisionAlias);
		dimisions.add(dimisionAlias);
	}

	/**
	 * 组装用户属性关联
	 * 
	 * @param eventName
	 * @param field
	 * @param dataType
	 */
	private void measureEventProperty(Measure measure) {
		int mId = joinCounter.getAndIncrement();
		String rightAlias = "t" + mId;
		String dimisionAlias = "d" + mId;

		String aggregatedSql = AggregatorBuilder.from(measure.getEventName())
				.withProperty(measure.getFieldType(), measure.getField()).filter(measure.getFilter())
				.apply(measure.getAggregator()).between(measure.getEarlistTime(), measure.getLatestTime())
				.build(dimisionAlias);
//		System.out.println(aggregatedSql);

		Join join = JoinBuilder.from(new Table(SqlConsts.TB_USER_PORTRAITS, PORTRAIT_ALIAS))
				.leftJoin(new DbCollection(aggregatedSql, rightAlias))
				.on(JoinCondition.equals(SqlFragments.column(SqlConsts.COL_USER_ID, PORTRAIT_ALIAS),
						SqlFragments.column(SqlConsts.COL_USER_ID, rightAlias)))
				.build();

		sb.join(join).select(dimisionAlias);
		dimisions.add(dimisionAlias);
	}

	public SqlPack build() {
		if (dimisions.size() == 0) {
			throw new IllegalArgumentException("缺少维度");
		}
		String alias = "final";
		String total = "total";
		String rowNumber = "rn";
		SelectBuilder gb = SelectBuilder.from(new DbCollection(sb.build(), alias)).groupBy(GROUP_NAME)
				.select(GROUP_NAME).groupBy(dimisions.get(0))
				.select(SqlFragments.toString(dimisions.get(0), dimisions.get(0)));
//		for (String dimision : dimisions) {
//			gb.groupBy(dimision).select(dimision);
//		}
		StringBuilder conditionSb = new StringBuilder(rowNumber);
		conditionSb.append(SqlFragments.LE);
		conditionSb.append(this.takes);
		String condition = conditionSb.toString();
		String sql = gb.select(SqlFragments.count("0", total))
				// 排序获取序号
				.wrap("w1").select(GROUP_NAME).select(dimisions.get(0)).select(total)
				.select(rowNumberOver(GROUP_NAME, order), rowNumber)
				// 用if then标记超过提取数的项
				.wrap("w2").select(GROUP_NAME).select(total)
				.select(SqlFragments.ifThen(condition, dimisions.get(0), "'" + SqlConsts.OTHER_MARK + "'"),
						dimisions.get(0))
				.select(SqlFragments.ifThen(condition, rowNumber, "999"), rowNumber)
				// 合并其他项
				.wrap("g").groupBy(GROUP_NAME).select(GROUP_NAME).groupBy(dimisions.get(0)).select(dimisions.get(0))
				.select("sum(" + total + ")", total).build();

		SqlPack sqlPack = new SqlPack();
		sqlPack.setSql(sql);
		sqlPack.setParamMap(paramMap);
		return sqlPack;
	}

	private String rowNumberOver(String partitionBy, Order... orders) {
		return String.format("row_number() over (partition by %s order by %s)", partitionBy, Stream.of(orders)
				.map(o -> o.getProperty() + " " + o.getDirection().name()).collect(Collectors.joining(" ")));
	}

}
