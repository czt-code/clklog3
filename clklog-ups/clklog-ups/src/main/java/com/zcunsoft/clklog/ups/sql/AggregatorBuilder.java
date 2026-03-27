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

import java.util.Objects;

import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.builder.JoinBuilder;
import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.models.BetweenFilter;
import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.builder.models.JoinCondition;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.AttrDataType;
import com.zcunsoft.clklog.sql.enums.EventAggregatorType;
import com.zcunsoft.clklog.sql.enums.FieldType;
import com.zcunsoft.clklog.sql.enums.NaNPropAggregatorType;
import com.zcunsoft.clklog.sql.enums.NumberPropAggregatorType;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.models.CustomProperty;
import com.zcunsoft.clklog.sql.models.Filter;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 聚合函数构建器
 * 
 * @author cheng
 *
 */
public class AggregatorBuilder {

	private final String eventName;
	private CustomProperty property;
	private boolean joinLogUser = false;
	private Filter filter;
	private String function;
	private BetweenFilter betweenFilter;

	private AggregatorBuilder(String eventName) {
		if (!StringUtils.hasText(eventName)) {
			throw new IllegalArgumentException("事件名称不能为空");
		}
		this.eventName = eventName;
	}

	public static AggregatorBuilder from(String eventName) {
		return new AggregatorBuilder(eventName);
	}

	public AggregatorBuilder withProperty(String propertyType, String propertyName) {
		if (StringUtils.hasText(propertyType) && StringUtils.hasText(propertyName)) {
			this.property = new CustomProperty(propertyType, propertyName);
		}
		return this;
	}

	public AggregatorBuilder filter(Filter filter) {
		if (Objects.nonNull(filter)) {
			this.filter = filter;
			if (filter.getFilters().stream().flatMap(c -> c.getConditions().stream())
					.anyMatch(c -> FieldType.User.getValue().equals(c.getFieldType()))) {
				this.joinLogUser = true;
			}
		}
		return this;
	}

	/**
	 * 设置聚合函数
	 * 
	 * @param function
	 * @return
	 */
	public AggregatorBuilder apply(String function) {
		this.function = function;
		return this;
	}

	/**
	 * 设置时间限制
	 * 
	 * @param after
	 * @param before
	 * @return
	 */
	public AggregatorBuilder between(String after, String before) {
		this.betweenFilter = new BetweenFilter(after, before);
		return this;
	}

	public String build(String alias) {
		if (!StringUtils.hasText(function)) {
			throw new IllegalArgumentException("聚合函数不能为空");
		}
		if (betweenFilter == null) {
			throw new IllegalArgumentException("事件区间不能为空");
		}
		Table tbEvent = new Table(EventStorage.PLACEHOLDER_LOG_EVENT, SqlConsts.TB_LOG_EVENT);
		SelectBuilder eventSelectBuilder = SelectBuilder.from(tbEvent).and(filter).and("project_name = :projectName")
				.and("event_name ='" + eventName + "'").and(betweenFilter.applyTo("log_time"))
				.select(SqlConsts.TB_LOG_EVENT + ".user_id");
		if (joinLogUser) {
			eventSelectBuilder.join(JoinBuilder.from(tbEvent)
					.leftJoin(new Table(EventStorage.PLACEHOLDER_LOG_USER, SqlConsts.TB_LOG_USER))
					.on(JoinCondition.equals(SqlConsts.TB_LOG_EVENT + ".user_id", SqlConsts.TB_LOG_USER + ".user_id"))
					.build());
		}
		String aggregateExp = SqlFragments.count("0", alias);
		if (Objects.isNull(this.property)) {
			EventAggregatorType aggregator = EventAggregatorType.parse(this.function);
			if (Objects.isNull(aggregator)) {
				throw new IllegalArgumentException("聚合函数错误");
			}
//			if (EventAggregatorType.general.equals(aggregator)) {
//				aggregateExp = SqlFragments.count("0", alias);
//			} else
			if (EventAggregatorType.distribution.equals(aggregator)) {
				eventSelectBuilder.select("stat_date", alias);
				aggregateExp = SqlFragments.countDistinct(alias, alias);
			}
		} else {
			String dataType = AttrDataType.NUMBER.getValue();
			if (NaNPropAggregatorType.uniqCount.getValue().equalsIgnoreCase(function)) {
				dataType = null;
				aggregateExp = SqlFragments.countDistinct(alias, alias);
			} else if (NumberPropAggregatorType.AVG.getValue().equalsIgnoreCase(function)) {
				aggregateExp = "avg(toFloat32(" + alias + ")) as " + alias;
			} else if (NumberPropAggregatorType.MAX.getValue().equalsIgnoreCase(function)) {
				aggregateExp = "max(toFloat32(" + alias + ")) as " + alias;
			} else if (NumberPropAggregatorType.MIN.getValue().equalsIgnoreCase(function)) {
				aggregateExp = "min(toFloat32(" + alias + ")) as " + alias;
			} else if (NumberPropAggregatorType.SUM.getValue().equalsIgnoreCase(function)) {
				aggregateExp = "sum(toFloat32(" + alias + ")) as " + alias;
			}
			String select = FieldType.Event.equals(property.getType())
					? buildEventProperty(property.getName(), dataType, SqlConsts.TB_LOG_EVENT)
					: buildUserProperty(property.getName(), dataType, SqlConsts.TB_LOG_USER);
			eventSelectBuilder.select(select, alias);
		}
		return SelectBuilder.from(new DbCollection(eventSelectBuilder.build())).groupBy(SqlConsts.COL_USER_ID)
				.select(SqlConsts.COL_USER_ID).select(aggregateExp).build();
	}

	/**
	 * 提取事件属性字段
	 * 
	 * @param field           属性名称
	 * @param dataType        属性类型
	 * @param collectionAlias 集合别名
	 * @return
	 */
	private String buildEventProperty(String field, String dataType, String collectionAlias) {
		if (AttrDataType.BOOL.getValue().equalsIgnoreCase(dataType)) {
			return EventStorage.eventProperty(field, "String", collectionAlias);
		} else if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType)) {
			return EventStorage.eventProperty(field, "Float32", collectionAlias);
		} else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(dataType)) {
			return EventStorage.eventProperty(field, "String", collectionAlias);
		} else {
			return EventStorage.eventProperty(field, "String", collectionAlias);
		}
	}

	/**
	 * 提取用户属性字段
	 * 
	 * @param field           属性名称
	 * @param dataType        属性类型
	 * @param collectionAlias 集合别名
	 * @return
	 */
	private String buildUserProperty(String field, String dataType, String collectionAlias) {
		if (AttrDataType.BOOL.getValue().equalsIgnoreCase(dataType)) {
			return EventStorage.userProperty(field, "String", collectionAlias);
		} else if (AttrDataType.NUMBER.getValue().equalsIgnoreCase(dataType)) {
			return EventStorage.userProperty(field, "Float32", collectionAlias);
		} else if (AttrDataType.DATETIME.getValue().equalsIgnoreCase(dataType)) {
			return EventStorage.userProperty(field, "String", collectionAlias);
		} else {
			return EventStorage.userProperty(field, "String", collectionAlias);
		}
	}

}
