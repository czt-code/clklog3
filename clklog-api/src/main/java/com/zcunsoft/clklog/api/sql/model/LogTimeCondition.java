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

import java.time.Instant;

import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 日志时间维度
 * 
 * @author cheng
 *
 */
public class LogTimeCondition implements DimensionCondition {

	public LogTimeCondition(Instant start, Instant end, String display) {
		this.start = start;
		this.end = end;
		this.display = display;
	}
	
	/**
	 * 起始时间
	 */
	private Instant start;

	/**
	 * 结束时间
	 */
	private Instant end;

	/**
	 * 维度展示
	 */
	private String display;

	public Instant getStart() {
		return start;
	}

	public void setStart(Instant start) {
		this.start = start;
	}

	public Instant getEnd() {
		return end;
	}

	public void setEnd(Instant end) {
		this.end = end;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	/**
	 * 字段别名
	 */
	private String alias = "log_time";

	@Override
	public String toConditionSql() {
		if (start == null || end == null) {
			throw new IllegalArgumentException("起始结束时间不能为空");
		}
		return alias + SqlFragments.GE + start.getEpochSecond() + SqlFragments.AND + alias + SqlFragments.LT
				+ end.getEpochSecond();
	}

	@Override
	public String getDisplay() {
		return display;
	}

	public void setDisplay(String display) {
		this.display = display;
	}

}
