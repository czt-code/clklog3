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

package com.zcunsoft.clklog.api.utils;

import java.text.DecimalFormat;

/**
 * 数学工具.
 */
public class MathUtils {

	private static final ThreadLocal<DecimalFormat> decimalFormat = ThreadLocal
			.withInitial(() -> new DecimalFormat("0.####"));

	/**
	 * 获取百分比.
	 *
	 * @param total 分母
	 * @param value 分子
	 * @return 百分比
	 */
	public static float getRateByMultip100(Long total, Long value) {
		float rate = total > 0 ? value * 1.0f / total : 0.0f;
		return Float.parseFloat(decimalFormat.get().format(rate * 100));
	}

	/**
	 * 计算比率.
	 *
	 * @param total 分母
	 * @param value 分子
	 * @return the float
	 */
	public static float computeRateDefaultOne(long total, long value) {
		return total > 0 ? value * 1.0f / total : (value > 0 ? 1.0f : 0.0f);
	}
}
