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

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.util.CollectionUtils;

import com.zcunsoft.clklog.sql.utils.SqlFragments;

/**
 * limit从句
 * 
 * @author cheng
 *
 */
public class LimitClause {

	/**
	 * 限制行数
	 */
	private Integer count;

	/**
	 * 排序
	 */
	private List<GroupByColumn> orders;

	public Integer getCount() {
		return count;
	}

	public void setCount(Integer count) {
		this.count = count;
	}

	public List<GroupByColumn> getOrders() {
		return orders;
	}

	public void setOrders(List<GroupByColumn> orders) {
		this.orders = orders;
	}

	public LimitClause() {
	}

	public LimitClause(int count) {
		this.count = count;
	}

	public LimitClause(int count, List<GroupByColumn> columns) {
		this(count);
		this.orders = columns;
	}

	public boolean isValid() {
		return count != null && count > 0;
	}

	public String toSql() {
		if (!isValid()) {
			return SqlFragments.EMPTY_STRING;
		}
		StringBuilder sb = new StringBuilder(SqlFragments.LIMIT);
		sb.append(count);
		if (!CollectionUtils.isEmpty(orders)) {
			sb.append(SqlFragments.BY);
			sb.append(orders.stream().map(c -> c.toSql()).collect(Collectors.joining(SqlFragments.COMMA)));
		}
		return sb.toString();
	}

}
