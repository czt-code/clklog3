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

package com.zcunsoft.clklog.api.sql.model;

/**
 * 漏斗sql常量
 */
public class FunnelSqlConstant {

	/**
	 * The constant FUNNEL_ALIAS.
	 */
	public static final String FUNNEL_ALIAS = "funnel";

	/**
	 * The constant LOG_USER_ALIAS.
	 */
	public static final String LOG_USER_ALIAS = "u";

	/**
	 * The constant USER_PROP_FIELD.
	 */
	@Deprecated
	public static final String USER_PROP_FIELD = "user_prop";
	/**
	 * The constant USER_ID_FIELD.
	 */
	public static final String USER_ID = "user_id";
	/**
	 * The constant EVENT_PROP_FIELD.
	 */
	@Deprecated
	public static final String EVENT_PROP_FIELD = "event_prop";
	/**
	 * log time column name
	 */
	public static final String LOG_TIME = "log_time";

	/**
	 * 度量值前缀
	 */
	public static final String MEASUREMENT_ALIAS_PREFIX = "_measurement_";

	/**
	 * 日期维度前缀
	 */
	public static final String DIM_DATE_ALIAS = "_dim_date_";

	/**
	 * 全日期维度
	 */
	public static final String DIM_DATE_ALL_ALIAS = "_dim_date_all_";

	/**
	 * 关联属性别名
	 */
	public static final String TRACE_ID = "_trace_id_";

	/**
	 * 关联属性头别名
	 */
	public static final String TRACE_SET = "_trace_set_";

	/**
	 * 关联属性集合别名
	 */
	public static final String TRACE_ALIAS = "_trace_";

	/**
	 * 关联属性前缀
	 */
	public static final String BY_FIELD_ALIAS = "_by_field_";

	/**
	 * 全局筛选属性前缀
	 */
	public static final String FILTER_FIELD_ALIAS = "_filter_field_";

	/**
	 * 空字符串
	 */
	public static final String EMPTY_STRING = "";

	/**
	 * 集合标记
	 */
	public static final String GROUPING_TAG = "_grouping_";

	/**
	 * 层序号
	 */
	public static final String LEVEL_INDEX = "level_index";

	/**
	 * 计数返回列名
	 */
	public static final String COUNT_0 = "total";

	/**
	 * 维度组合列名
	 */
	public static final String DIM_COMBINATION = "_combination_";
}
