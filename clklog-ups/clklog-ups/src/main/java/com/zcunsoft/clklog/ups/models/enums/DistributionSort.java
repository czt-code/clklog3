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

package com.zcunsoft.clklog.ups.models.enums;

import java.util.Locale;

/**
 * 群画像分布排序类型
 * 
 * @author cheng
 *
 */
public enum DistributionSort {
	/**
	 * 计数
	 */
	COUNT("total"),

	/**
	 * 维度值
	 */
	DIMENSION("d0");
	
	private final String column;

	DistributionSort(String column) {
		this.column = column;
	}

	public String getColumn() {
		return this.column;
	}
	
	/**
	 * Returns the {@link DistributionSort} enum for the given {@link String} value.
	 *
	 * @param value
	 * @throws IllegalArgumentException in case the given value cannot be parsed
	 *                                  into an enum value.
	 * @return
	 */
	public static DistributionSort fromString(String value) {
		try {
			return DistributionSort.valueOf(value.toUpperCase(Locale.US));
		} catch (Exception e) {
			throw new IllegalArgumentException(String.format("排序字段'%s'无效，仅支持'count'或'dimension'。", value), e);
		}
	}
}
