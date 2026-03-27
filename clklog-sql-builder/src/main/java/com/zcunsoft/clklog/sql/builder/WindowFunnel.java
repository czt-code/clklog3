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

import java.util.Map;

import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * windowFunnel函数构造器
 * 
 * @author cheng
 *
 */
public class WindowFunnel {

	private final String timestamp;
	private Long window;
	private String[] events;
	private Map<String, String> extraConditions;

	private WindowFunnel(String timestamp) {
		this.timestamp = timestamp;
	}

	public static WindowFunnel timestamp(String timeField) {
		return new WindowFunnel(timeField);
	}

	public WindowFunnel in(long window) {
		this.window = window;
		return this;
	}

	/**
	 * 设置事件额外条件
	 * <p>
	 * 主要是维度
	 * 
	 * @param extraConditions
	 * @return this
	 */
	public WindowFunnel conditions(Map<String, String> extraConditions) {
		if (extraConditions != null) {
			this.extraConditions = extraConditions;
		}
		return this;
	}

	/**
	 * 顺序设置cond事件
	 * 
	 * @param events 事件列表
	 * @return this
	 */
	public WindowFunnel events(String... events) {
		this.events = events;
		return this;
	}

	/**
	 * 构建windowFunnel语句
	 * 
	 * @return
	 */
	public String build() {
		if (window == null || events == null || events.length == 0) {
			throw new IllegalArgumentException("缺少windowFunnel参数");
		}
		StringBuilder sb = new StringBuilder("windowFunnel");
		sb.append("(" + window + ")");
		sb.append("(" + timestamp);
		for (String event : events) {
			sb.append(", event_name ='" + event + "'");
			if (extraConditions != null && extraConditions.containsKey(event)) {
				sb.append(SqlFragments.AND);
				sb.append(extraConditions.get(event));
			}
		}
		sb.append(")");
		return sb.toString();
	}

	// Getters (可选)
	public String getTimeField() {
		return timestamp;
	}

	public long getWindow() {
		return window;
	}

	public String[] getEvents() {
		return events;
	}

}
