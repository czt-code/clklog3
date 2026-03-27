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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import com.zcunsoft.clklog.api.models.eventanalysis.FunnelLayer;
import com.zcunsoft.clklog.api.models.eventanalysis.FunnelWindow;
import com.zcunsoft.clklog.api.sql.model.FunnelMeasurement;
import com.zcunsoft.clklog.api.sql.model.FunnelSqlConstant;
import com.zcunsoft.clklog.sql.builder.SelectBuilder;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.builder.models.Table;
import com.zcunsoft.clklog.sql.enums.DimensionType;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.enums.TimeType;
import com.zcunsoft.clklog.sql.models.BaseFilter;
import com.zcunsoft.clklog.sql.models.Filter;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 单层漏斗sql构建器
 */
public class WindowFunnelLayerSqlBuilder {

	/**
	 * 以漏斗层定义初始化
	 *
	 * @param funnelLayer 单层漏斗查询模型
	 * @param layerIndex  漏斗层索引
	 * @return builder示例
	 */
	public static WindowFunnelLayerSqlBuilder from(FunnelLayer funnelLayer, int layerIndex) {
		return new WindowFunnelLayerSqlBuilder(funnelLayer, layerIndex);
	}

	/**
	 * 原始漏斗层定义
	 */
	private final FunnelLayer funnelLayer;
	/**
	 * 默认选择字段
	 */
	private List<SelectColumn> selectColumns = new ArrayList<>(Arrays.asList(new SelectColumn("log_time"),
			new SelectColumn("event_name"), new SelectColumn(FunnelSqlConstant.USER_ID)));
	/**
	 * 度量值
	 */
	private FunnelMeasurement measurement;
	/**
	 * 全局过滤条件
	 */
	private List<BaseFilter> extraFilters = new ArrayList<>();
	/**
	 * 转化窗口
	 */
	private FunnelWindow window;
	/**
	 * 关联属性字段
	 */
	private SelectColumn relevanceColumn;
	/**
	 * 漏斗层序号
	 */
	private final Integer layerIndex;
	/**
	 * 漏斗层别名
	 */
	public final String alias;
	/**
	 * 日期维度类型
	 */
	public DimensionType dimTimeSlot = DimensionType.day;

	/**
	 * 构造器
	 * 
	 * @param funnelLayer 漏斗层定义
	 * @param layerIndex  漏斗层序号
	 */
	private WindowFunnelLayerSqlBuilder(FunnelLayer funnelLayer, int layerIndex) {
		this.funnelLayer = funnelLayer;
		this.layerIndex = layerIndex;
		this.alias = "l" + layerIndex;
		if (StringUtils.isNotBlank(funnelLayer.getRelevanceField())) {
			relaventBy(funnelLayer.getRelevanceField());
		}
	}

	/**
	 * 构建方法
	 *
	 * @return 单层漏斗sql
	 */
	public SelectBuilder build() {
		if (Objects.isNull(funnelLayer) || Objects.isNull(measurement) || Objects.isNull(window)) {
			throw new IllegalArgumentException("参数不能为空值");
		}
		if (relevanceColumn != null) {
			selectColumns.add(relevanceColumn);
		}
		SelectBuilder sb = SelectBuilder.from(new Table(EventStorage.PLACEHOLDER_LOG_EVENT, SqlConsts.TB_LOG_EVENT))
				.and("project_name = :projectName").and("stat_date >= :afterDate").and("stat_date <= :beforeDate")
				.and("event_name = '" + funnelLayer.getEventName() + "'").and(funnelLayer.getFilter())
				.select(selectColumns);
		if (extraFilters.size() > 0) {
			sb.and(Filter.and(extraFilters));
		}

		// 提取日期维度逻辑：
		// 因为clickhouse的timeSlots函数只能返回utc时间，非首层漏斗以log_time加8小时减去转化周期时间为startTime（duration不能用负值）,
		// 转化周期为duration，维度单位为size，用timeSlots函数取到事件可能对应的日期维度列表。再以arrayJoin展开，达到一条记录分多个group的效果。
		if (layerIndex == 0) {
			sb.select(formatDateTime(FunnelSqlConstant.LOG_TIME), FunnelSqlConstant.DIM_DATE_ALIAS);
		} else {
			// 转化周期总秒数
			Long totalSeconds = window.toSeconds();
			// 因timeSlots函数只返回utc时间，最终偏移还要减去时区偏移
			// TODO: 改为系统时区/区间改可配置
			String gmt0DateTime = SqlFragments.dateAdd(FunnelSqlConstant.LOG_TIME, TimeType.second,
					28800l - totalSeconds);
			String[] exposes = selectColumns.stream()
					.map(sc -> StringUtils.isNotEmpty(sc.getAlias()) ? sc.getAlias() : sc.getExpression())
					.toArray(String[]::new);

			sb = sb.select(String.format("timeSlots(toDateTime(%s), %d, %d)", gmt0DateTime, totalSeconds, 86400),
					FunnelSqlConstant.DIM_DATE_ALIAS).wrap("ts_" + layerIndex, exposes)
					.select(String.format("arrayJoin(arrayDistinct(arrayMap(x -> %s, %s)))", formatDateTime("x"),
							FunnelSqlConstant.DIM_DATE_ALIAS), FunnelSqlConstant.DIM_DATE_ALIAS);
		}
		return sb;
	}

	/**
	 * 提取分组属性
	 * <p>
	 * json类型格式
	 * 
	 * @param propertyName 属性名称
	 * @param dataType     数据类型
	 * @param alias        字段别名
	 * @return this
	 */
	public WindowFunnelLayerSqlBuilder byProperty(String propertyName, String alias) {
		SelectColumn column = new SelectColumn(EventStorage.eventProperty(propertyName, "String"), alias);
		selectColumns.add(column);
		return this;
	}

	/**
	 * 设置时间维度周期
	 * 
	 * @param timeSlot 维度周期
	 * @return this
	 */
	public WindowFunnelLayerSqlBuilder byTimeSlot(DimensionType timeSlot) {
		assert timeSlot != null;
		this.dimTimeSlot = timeSlot;
		return this;
	}

	/**
	 * 构建预估事件数语句
	 *
	 * @return 单层漏斗事件预估sql
	 */
	public SelectBuilder estimate() {
		if (Objects.isNull(funnelLayer) || Objects.isNull(measurement) || Objects.isNull(window)) {
			throw new IllegalArgumentException("参数不能为空值");
		}
		SelectBuilder sb = SelectBuilder.from(new Table(EventStorage.PLACEHOLDER_LOG_EVENT, SqlConsts.TB_LOG_EVENT))
				.and("project_name = :projectName").and("stat_date >= :afterDate").and("stat_date <= :beforeDate")
				.and("event_name = '" + funnelLayer.getEventName() + "'").and(funnelLayer.getFilter())
				.select("event_name");
		if (extraFilters.size() > 0) {
			sb.and(Filter.and(extraFilters));
		}
		return sb;
	}

	/**
	 * 增加全局过滤
	 * 
	 * @param filter 过滤条件
	 * @return this
	 */
	public WindowFunnelLayerSqlBuilder filter(BaseFilter filter) {
		assert filter != null;
		extraFilters.add(filter);
		return this;
	}

	/**
	 * 格式化时间维度字符串
	 * 
	 * @param expression 表达式
	 * @return sql片段
	 */
	private String formatDateTime(String expression) {
		if (DimensionType.month.equals(dimTimeSlot)) {
			return SqlFragments.formatDatetime(expression, "%Y-%m");
		} else if (DimensionType.week.equals(dimTimeSlot)) {
			return SqlFragments.formatDatetime(expression, "%Y-%V");
		} else {
			return SqlFragments.formatYMD(expression);
		}
	}

	/**
	 * 设置度量值
	 *
	 * @param measurement 度量值
	 * @return this
	 */
	public WindowFunnelLayerSqlBuilder measure(FunnelMeasurement measurement) {
		assert measurement != null;
		this.measurement = measurement;
		return this;
	}

	/**
	 * 提取空属性
	 * <p>
	 * 为union all对齐
	 * 
	 * @param alias 别名
	 * @return
	 */
	public WindowFunnelLayerSqlBuilder MockProperty(String alias) {
		SelectColumn column = new SelectColumn("null", alias);
		selectColumns.add(column);
		return this;
	}

	/**
	 * 提取关联属性
	 *
	 * @param fieldName 关联属性名
	 * @return this
	 */
	public WindowFunnelLayerSqlBuilder relaventBy(String fieldName) {
		relevanceColumn = new SelectColumn(EventStorage.eventProperty(fieldName, "String"), FunnelSqlConstant.TRACE_ID);
		return this;
	}

	/**
	 * 构建线索头
	 * 
	 * @return
	 */
	public SelectBuilder threadSet() {
		if (Objects.isNull(funnelLayer)) {
			throw new IllegalArgumentException("参数不能为空值");
		}
		return SelectBuilder.from(new Table(EventStorage.PLACEHOLDER_LOG_EVENT, SqlConsts.TB_LOG_EVENT))
				.and("project_name = :projectName").and("stat_date >= :afterDate").and("stat_date <= :beforeDate")
				.and("event_name = '" + funnelLayer.getEventName() + "'").and(funnelLayer.getFilter())
				.groupBy(FunnelSqlConstant.USER_ID).select(FunnelSqlConstant.USER_ID)
				.select("groupArrayDistinct(" + relevanceColumn.getExpression() + ")", FunnelSqlConstant.TRACE_SET);
	}

	/**
	 * 设置窗口期
	 * 
	 * @param window 漏斗窗口
	 * @return this
	 */
	public WindowFunnelLayerSqlBuilder within(FunnelWindow window) {
		assert window != null;
		this.window = window;
		return this;
	}

}
