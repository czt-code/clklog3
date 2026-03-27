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

package com.zcunsoft.clklog.sql.builder;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import com.zcunsoft.clklog.sql.builder.models.BetweenFilter;
import com.zcunsoft.clklog.sql.builder.models.DbCollection;
import com.zcunsoft.clklog.sql.builder.models.SelectColumn;
import com.zcunsoft.clklog.sql.enums.SqlConsts;
import com.zcunsoft.clklog.sql.models.Sequence;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 行为序列sql构建器
 */
public class SequenceSqlBuilder {

	private static final String EVENT_POOL_ALIAS = "u0";

	/**
	 * 初始化builder
	 * 
	 * @param sequence 漏斗查询模型
	 * @return builder示例
	 */
	public static SequenceSqlBuilder from(Sequence sequence) {
		return new SequenceSqlBuilder(sequence);
	}

	private final Sequence sequence;

	/**
	 * 构造器
	 * 
	 * @param sequence 漏斗查询模型
	 */
	protected SequenceSqlBuilder(Sequence sequence) {
		this.sequence = sequence;
	}

	/**
	 * 构造方法
	 * 
	 * @return 序列层sql
	 */
	public String build() {
		String[] eventNames = sequence.getSteps().stream().map(s -> s.getEventName()).toArray(String[]::new);
		BetweenFilter betweenFilter = new BetweenFilter(sequence.getEarlistTime(), sequence.getLatestTime());
		AtomicInteger layerIndexer = new AtomicInteger(0);
		// 单独查询每层sql后union
		List<SelectBuilder> stepSelects = sequence.getSteps().stream()
				.map(l -> StepSqlBuilder.from(l, layerIndexer.getAndIncrement())
						.between(betweenFilter).build())
				.collect(Collectors.toList());

		SelectBuilder lastInChainBuilder = SelectBuilder
				.from(new DbCollection(
						stepSelects.stream().map(ss -> ss.build()).collect(Collectors.joining(SqlFragments.UNION_ALL)),
						EVENT_POOL_ALIAS))
				.groupBy(SqlConsts.COL_USER_ID).select(SqlConsts.COL_USER_ID).select(WindowFunnel
						.timestamp("toDateTime(log_time)").in(betweenFilter.window()).events(eventNames).build(),
						"level");

		return lastInChainBuilder.wrap("u1")
				.select(new SelectColumn(
						SqlFragments.ifThen("level=" + eventNames.length, SqlConsts.COL_USER_ID, "null"),
						SqlConsts.COL_USER_ID))
				.build();
	}

//	/**
//	 * 构造方法
//	 * 
//	 * @return 序列层sql
//	 */
//	@Deprecated
//	public String build() {
//		AtomicInteger layerIndexer = new AtomicInteger(0);
//		List<DbCollection> steps = sequence.getSteps().stream()
//				.map(l -> StepSqlBuilder.from(l, layerIndexer.getAndIncrement())
//						.between(sequence.getEarlistTime(), sequence.getLatestTime()).build())
//				.collect(Collectors.toList());
//
//		StringBuilder conditionSb = new StringBuilder();
//		for (int i = steps.size() - 1; i > 0; i--) {
//			conditionSb.append(steps.get(i).getAlias() + ".log_time");
//			conditionSb.append(SqlFragments.GE);
//			conditionSb.append(steps.get(i - 1).getAlias() + ".log_time");
//			if (i > 1) {
//				conditionSb.append(SqlFragments.AND);
//			}
//		}
//
//		return chainJoin(steps).select(new SelectColumn(
//				SqlFragments.ifThen(conditionSb.toString(), steps.get(0).getAlias() + ".user_id", "null"), "user_id"))
//				.build();
//	}
//
//	/**
//	 * 串联join每层漏斗
//	 * 
//	 * @param funnelLayerSqls 单层漏斗sql
//	 * @return 多层漏斗collection sql
//	 */
//	@Deprecated
//	protected SelectBuilder chainJoin(List<DbCollection> steps) {
//		if (CollectionUtils.isEmpty(steps)) {
//			throw new IllegalArgumentException();
//		}
//		DbCollection master = steps.get(0);
//		SelectBuilder cjsb = SelectBuilder.from(master);
//		for (int i = 1; i < steps.size(); i++) {
//			DbCollection right = steps.get(i);
//			cjsb.join(JoinBuilder.from(master).leftJoin(right)
//					.on(JoinCondition.equals(master.getAlias() + ".user_id", right.getAlias() + ".user_id")).build());
//		}
//		return cjsb;
//	}

}
