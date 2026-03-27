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

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.enums.BoolAttrFuncType;
import com.zcunsoft.clklog.sql.enums.DateTimeAttrFuncType;
import com.zcunsoft.clklog.sql.enums.ListAttrFuncType;
import com.zcunsoft.clklog.sql.enums.NumberAttrFuncType;
import com.zcunsoft.clklog.sql.enums.StringAttrFuncType;
import com.zcunsoft.clklog.sql.enums.TimeType;
import com.zcunsoft.clklog.sql.models.Condition;
import com.zcunsoft.clklog.sql.utils.Formatters;
import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 条件语句构建器
 * 
 * @author cheng
 *
 */
public interface ConditionSqlBuilder {

	String build();

	Condition getCondition();

	String getExpression();

	String isSet();

	String isNotSet();

	/**
	 * 组装字符串条件sql
	 * 
	 * @return
	 */
	default String buildStringAttrCondition() {
		String conditionSql = "";
		String func = getCondition().getFunction();
		String expressionSql = getExpression();
		if (StringAttrFuncType.equal.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " in " + buildInFuncValues(getCondition().getParams());
		} else if (StringAttrFuncType.notEqual.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " not in " + buildInFuncValues(getCondition().getParams());
		} else if (StringAttrFuncType.contains.getValue().equalsIgnoreCase(func)) {
			conditionSql = " match(" + expressionSql + "," + buildLikeFuncValues(getCondition().getParams()) + ")";
		} else if (StringAttrFuncType.noContains.getValue().equalsIgnoreCase(func)) {
			conditionSql = " not match(" + expressionSql + "," + buildLikeFuncValues(getCondition().getParams()) + ")";
		} else if (StringAttrFuncType.isEmpty.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " = ''";
		} else if (StringAttrFuncType.isNotEmpty.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " <> ''";
		} else if (StringAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
			conditionSql = isSet();
		} else if (StringAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
			conditionSql = isNotSet();
		} else if (StringAttrFuncType.match.getValue().equalsIgnoreCase(func)) {
			conditionSql = " match(" + expressionSql + ",'" + getCondition().getParams().get(0) + "')";
		} else if (StringAttrFuncType.notMatch.getValue().equalsIgnoreCase(func)) {
			conditionSql = " not match(" + expressionSql + ",'" + getCondition().getParams().get(0) + "')";
		}
		return conditionSql;
	}

	/**
	 * 组装列表条件sql
	 * 
	 * @param condition
	 * @return
	 */
	default String buildListAttrCondition() {
		String conditionSql = "";
		String func = getCondition().getFunction();
		String expressionSql = getExpression();

		if (ListAttrFuncType.contains.getValue().equalsIgnoreCase(func)) {
			conditionSql = " hasAll(" + expressionSql + "," + buildListLikeFuncValues(getCondition().getParams()) + ")";
		} else if (ListAttrFuncType.noContains.getValue().equalsIgnoreCase(func)) {
			conditionSql = " not hasAll(" + expressionSql + "," + buildListLikeFuncValues(getCondition().getParams())
					+ ")";
		} else if (ListAttrFuncType.isEmpty.getValue().equalsIgnoreCase(func)) {
			conditionSql = " empty(" + expressionSql + ")";
		} else if (ListAttrFuncType.isNotEmpty.getValue().equalsIgnoreCase(func)) {
			conditionSql = " notEmpty(" + expressionSql + ")";
		} else if (ListAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
			conditionSql = isSet();
		} else if (ListAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
			conditionSql = isNotSet();
		}
		return conditionSql;
	}

	/**
	 * 组装日期条件sql
	 * 
	 * @return
	 */
	default String buildDateTimeAttrCondition() {
		String conditionSql = "";
		Condition condition = getCondition();
		String func = condition.getFunction();
		String expressionSql = getExpression();
		if (DateTimeAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
			return isSet();
		} else if (DateTimeAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
			return isNotSet();
		} else if (DateTimeAttrFuncType.absolute_between.getValue().equalsIgnoreCase(func)) {
			if (condition.getParams() != null) {
				Timestamp start = null;
				Timestamp end = null;
				if (condition.getParams().size() >= 1) {
					start = toTimestamp(condition.getParams().get(0));
					if (condition.getParams().size() >= 2) {
						end = toTimestamp(condition.getParams().get(1));
					}
				}
				conditionSql = buildDateTimeCompareSql(expressionSql, start, end);
			}
		} else if (DateTimeAttrFuncType.extract_between.getValue().equalsIgnoreCase(func)) {
			if (condition.getParams() != null) {
				int startHour = -1;
				int endHour = -1;
				if (condition.getParams().size() >= 1) {
					startHour = toInt(condition.getParams().get(0));
					if (condition.getParams().size() >= 2) {
						endHour = toInt(condition.getParams().get(1));
					}
				}
				conditionSql = buildDateTimeInHourCompareSql(expressionSql, startHour, endHour);
			}
		} else if (DateTimeAttrFuncType.relative_within.getValue().equalsIgnoreCase(func)) {
			if (condition.getParams() != null) {
				Timestamp start = null;
				long now = System.currentTimeMillis();
				Timestamp end = new Timestamp(now);
				if (condition.getParams().size() == 2) {
					int before = toInt(condition.getParams().get(0));
					if (before != -1) {
						int interval = 0;
						if (TimeType.second.getValue().equalsIgnoreCase(condition.getParams().get(1))) {
							interval = 1;
						} else if (TimeType.minute.getValue().equalsIgnoreCase(condition.getParams().get(1))) {
							interval = 60;
						} else if (TimeType.hour.getValue().equalsIgnoreCase(condition.getParams().get(1))) {
							interval = 3600;
						} else if (TimeType.day.getValue().equalsIgnoreCase(condition.getParams().get(1))) {
							interval = 86400;
						}
						start = new Timestamp(now - before * interval * 1000L);
					}
				}
				conditionSql = buildDateTimeCompareSql(expressionSql, start, end);
			}

		} else if (DateTimeAttrFuncType.relative_between.getValue().equalsIgnoreCase(func)) {
			if (condition.getParams() != null) {
				Timestamp start = null;
				Timestamp end = null;
				long now = System.currentTimeMillis();
				if (condition.getParams().size() >= 1) {
					int iStart = toInt(condition.getParams().get(0));
					if (iStart != -1) {
						start = new Timestamp(now - iStart * 86400000L);
					}
					if (condition.getParams().size() >= 2) {
						int iEnd = toInt(condition.getParams().get(1));
						if (iEnd != -1) {
							end = new Timestamp(now - iEnd * 86400000L);
						}
					}
				}
				conditionSql = buildDateTimeCompareSql(expressionSql, start, end);
			}
		}
		if (StringUtils.hasText(conditionSql)) {
			conditionSql = isSet() + SqlFragments.AND + conditionSql;
		}
		return conditionSql;
	}

	/**
	 * 组装数值条件sql
	 * 
	 * @return
	 */
	default String buildNumberAttrCondition() {
		String conditionSql = "";
		String func = getCondition().getFunction();
		String expressionSql = getExpression();
		if (NumberAttrFuncType.equal.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " in " + buildInFuncValues(getCondition().getParams());
		} else if (NumberAttrFuncType.notEqual.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " not in " + buildInFuncValues(getCondition().getParams());
		} else if (NumberAttrFuncType.greater.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " > '" + getCondition().getParams().get(0) + "'";
		} else if (NumberAttrFuncType.less.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " < '" + getCondition().getParams().get(0) + "'";
		} else if (NumberAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
			conditionSql = isSet();
		} else if (NumberAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
			conditionSql = isNotSet();
		} else if (NumberAttrFuncType.between.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " >= '" + getCondition().getParams().get(0) + "' and " + expressionSql
					+ " <= '" + getCondition().getParams().get(1) + "'";
		}
		return conditionSql;
	}

	/**
	 * 组装布尔条件sql
	 * 
	 * @return
	 */
	default String buildBoolAttrCondition() {
		String conditionSql = "";
		String func = getCondition().getFunction();
		String expressionSql = getExpression();
		if (BoolAttrFuncType.isFalse.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " = 'false'";
		} else if (BoolAttrFuncType.isTrue.getValue().equalsIgnoreCase(func)) {
			conditionSql = expressionSql + " = 'true'";
		} else if (BoolAttrFuncType.isSet.getValue().equalsIgnoreCase(func)) {
			conditionSql = isSet();
		} else if (BoolAttrFuncType.notSet.getValue().equalsIgnoreCase(func)) {
			conditionSql = isNotSet();
		}
		return conditionSql;
	}

	static String buildInFuncValues(List<String> valueList) {
		return "('" + String.join("','", valueList) + "')";
	}

	static String buildLikeFuncValues(List<String> valueList) {
		return "'(" + String.join("|", valueList) + ")'";
	}

	static String buildListLikeFuncValues(List<String> valueList) {
		return "['" + String.join("','", valueList) + "']";
	}

	static String buildDateTimeCompareSql(String fieldSql, Timestamp start, Timestamp end) {
		String conditionSql = "";
		List<String> timeCompareList = new ArrayList<>();
		if (start != null) {
			timeCompareList.add(fieldSql + " >= '" + Formatters.toDateTimeString(start) + "'");
		}
		if (end != null) {
			timeCompareList.add(fieldSql + " <= '" + Formatters.toDateTimeString(end) + "'");
		}
		if (!timeCompareList.isEmpty()) {
			conditionSql = String.join(SqlFragments.AND, timeCompareList);
		}
		return conditionSql;
	}

	static String buildDateTimeInHourCompareSql(String fieldSql, int start, int end) {
		String conditionSql = "";
		List<String> timeCompareList = new ArrayList<>();
		if (start != -1) {
			timeCompareList.add("toHour(" + fieldSql + ") >= '" + start + "'");
		}
		if (end != -1) {
			timeCompareList.add("toHour(" + fieldSql + ") <= '" + end + "'");
		}
		if (!timeCompareList.isEmpty()) {
			conditionSql = String.join(SqlFragments.AND, timeCompareList);
		}
		return conditionSql;
	}

	static Timestamp toTimestamp(String time) {
		Timestamp ts = null;
		try {
			ts = Timestamp.valueOf(time);
		} catch (Exception ex) {
			System.out.println("toTimestamp error " + time);
			ex.printStackTrace();
		}
		return ts;
	}

	static int toInt(String timeHour) {
		int iTimeHour = -1;
		try {
			iTimeHour = Integer.parseInt(timeHour);
		} catch (Exception ex) {
			System.out.println("toInt error " + timeHour);
			ex.printStackTrace();
		}
		return iTimeHour;
	}

}
