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

package com.zcunsoft.clklog.sql.builder.models;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * 时间段过滤
 * 
 * @author cheng
 *
 */
public class BetweenFilter {

	private static final Pattern ABSOLUTE_TIME = Pattern.compile("^\\d{10,}$");
	private static final Pattern RELATIVE_TIME = Pattern.compile("^(-?[0-9]+)(day|hour|week|month)$");
	private static final String NOW = "now";
	private static final DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
			.withZone(ZoneId.of("UTC"));
//	private static final ZoneOffset PLUS_8 = ZoneOffset.ofHours(8);

	/**
	 * 开始时间
	 */
	private final String after;
	/**
	 * 截止时间
	 */
	private final String before;

	public BetweenFilter(String after, String before) {
		if (!StringUtils.hasLength(after) || !StringUtils.hasLength(before)) {
			throw new IllegalArgumentException("时间区间格式错误");
		}
		this.after = after;
		this.before = before;
	}

	/**
	 * 组装过滤条件
	 * 
	 * @param field 过滤字段
	 * @return sql片段
	 */
	public String applyTo(String field) {
		StringBuilder sb = new StringBuilder();
		Matcher matcher;
		if (NOW.equals(after)) {
			sb.append(field + " >= now()");
		} else if ((matcher = ABSOLUTE_TIME.matcher(after)).matches()) {
			Instant iAfter = Instant.ofEpochSecond(Long.valueOf(after));
			sb.append(field + " >= toDateTime('" + dtFormatter.format(iAfter) + "', 'UTC')");
		} else if ((matcher = RELATIVE_TIME.matcher(after)).matches()) {
			sb.append(field + " >= date_add(" + matcher.group(2) + "," + matcher.group(1) + ", now())");
		} else {
			throw new IllegalArgumentException("时间区间格式错误");
		}
		sb.append(SqlFragments.AND);
		if (NOW.equals(before)) {
			sb.append(field + " <= now()");
		} else if ((matcher = ABSOLUTE_TIME.matcher(before)).matches()) {
			Instant iBefore = Instant.ofEpochSecond(Long.valueOf(before));
			sb.append(field + " <= toDateTime('" + dtFormatter.format(iBefore) + "', 'UTC')");
		} else if ((matcher = RELATIVE_TIME.matcher(before)).matches()) {
			sb.append(field + " <= date_add(" + matcher.group(2) + "," + matcher.group(1) + ", now())");
		} else {
			throw new IllegalArgumentException("时间区间格式错误");
		}
		return sb.toString();
	}

	/**
	 * 获取时间窗口（单位秒）
	 * 
	 * @return 秒数
	 */
	public long window() {
		Instant iNow = Instant.now();
		Instant iBefore = iNow, iAfter = iNow;
		Matcher matcher;
		if ((matcher = ABSOLUTE_TIME.matcher(after)).matches()) {
			iAfter = Instant.ofEpochSecond(Long.valueOf(after));
		} else if ((matcher = RELATIVE_TIME.matcher(after)).matches()) {
			ChronoUnit unit = tryParse(matcher.group(2));
			iAfter = iAfter.plus(Long.valueOf(matcher.group(1)), unit);
		} else if (!NOW.equals(after)) {
			throw new IllegalArgumentException("时间区间格式错误");
		}
		if ((matcher = ABSOLUTE_TIME.matcher(before)).matches()) {
			iBefore = Instant.ofEpochSecond(Long.valueOf(before));
		} else if ((matcher = RELATIVE_TIME.matcher(before)).matches()) {
			ChronoUnit unit = tryParse(matcher.group(2));
			iBefore = iBefore.plus(Long.valueOf(matcher.group(1)), unit);
		} else if (!NOW.equals(before)) {
			throw new IllegalArgumentException("时间区间格式错误");
		}
		return iBefore.getEpochSecond() - iAfter.getEpochSecond();
	}

	private ChronoUnit tryParse(String relativeTimeUnit) {
		if ("day".equalsIgnoreCase(relativeTimeUnit)) {
			return ChronoUnit.DAYS;
		} else if ("hour".equalsIgnoreCase(relativeTimeUnit)) {
			return ChronoUnit.HOURS;
		} else if ("week".equalsIgnoreCase(relativeTimeUnit)) {
			return ChronoUnit.WEEKS;
		} else if ("month".equalsIgnoreCase(relativeTimeUnit)) {
			return ChronoUnit.MONTHS;
		} else {
			return ChronoUnit.DAYS;
		}
	}

}
