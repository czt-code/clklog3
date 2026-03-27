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

/**
 *
 */
package com.zcunsoft.clklog.manage.models.ck;

import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

import com.zcunsoft.clklog.manage.commons.PropertyType;

import lombok.Data;

/**
 * 事件属性操作记录
 */
@Data
public class LogEventPropertyOper implements Delayed {

	/**
	 * 重试次数上限
	 */
	public static final int RETRY_LIMIT = 10;

	/**
	 * 重试次数
	 */
	private int retry = 0;

	/**
	 * 操作者
	 */
	private String oper;

	/**
	 * 事件ID
	 */
	private String eventId;

	/**
	 * 属性ID
	 */
	private String propertyId;

	/**
	 * 操作类型
	 */
	private String type;

	/**
	 * 属性类型
	 */
	private PropertyType propertyType;

	/**
	 * 默认启动时间
	 */
	private long startTime = System.currentTimeMillis() + 1000;

	@Override
	public int compareTo(Delayed o) {
		return Long.valueOf(this.startTime - ((LogEventPropertyOper) o).startTime).intValue();
	}

	@Override
	public long getDelay(TimeUnit unit) {
		long diff = startTime - System.currentTimeMillis();
		return unit.convert(diff, TimeUnit.MILLISECONDS);
	}

	/**
	 * 到达重试上限则丢弃
	 *
	 * @return {@link LogEventPropertyOper }
	 */
	public LogEventPropertyOper retry() {
		if (this.retry++ > RETRY_LIMIT) {
			return null;
		}
		this.startTime = System.currentTimeMillis() + this.retry * 1000L;
		return this;
	}

}
