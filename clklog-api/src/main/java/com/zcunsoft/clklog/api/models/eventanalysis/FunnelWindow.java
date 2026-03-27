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

package com.zcunsoft.clklog.api.models.eventanalysis;

import com.zcunsoft.clklog.api.models.enums.FunnelWindowUnit;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 漏斗窗口
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FunnelWindow {

	/**
	 * seconds in one minute
	 */
	private static final long SIM = 60l;

	/**
	 * 数词
	 */
	@Schema(description = "数词")
	private int numeral = 0;

	/**
	 * 单位
	 */
	@Schema(description = "单位")
	private FunnelWindowUnit unit;

	/**
	 * 向上取整至天
	 * 
	 * @return
	 */
	public FunnelWindow roundUpToDay() {
		if (numeral <= 0) {
			return d0();
		}
		if (FunnelWindowUnit.HOUR.equals(unit)) {
			return new FunnelWindow((int) Math.ceil(this.numeral * 1d / 24), FunnelWindowUnit.DAY);
		} else if (FunnelWindowUnit.MINUTE.equals(unit)) {
			return new FunnelWindow((int) Math.ceil(this.numeral * 1d / 1440), FunnelWindowUnit.DAY);
		} else {
			return this;
		}
	}

	/**
	 * 合秒数
	 * 
	 * @return 合秒数
	 */
	public long toSeconds() {
		if (numeral <= 0) {
			return 0;
		}
		if (FunnelWindowUnit.HOUR.equals(unit)) {
			return numeral * 60 * SIM;
		} else if (FunnelWindowUnit.MINUTE.equals(unit)) {
			return numeral * SIM;
		} else {
			return numeral * 24 * 60 * SIM;
		}
	}

	public static FunnelWindow d0() {
		return new FunnelWindow(0, FunnelWindowUnit.DAY);
	}

}
