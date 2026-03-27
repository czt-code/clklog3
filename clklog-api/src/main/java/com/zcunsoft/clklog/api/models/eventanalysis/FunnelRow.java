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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 每个维度组合对应的漏斗结果
 * 
 * @author cheng
 *
 */
@Getter
@Setter
public class FunnelRow implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8455207356802725907L;

	public FunnelRow() {
	}

	/**
	 * 以漏斗层数初始化
	 * 
	 * @param layerCount
	 */
	public FunnelRow(int layerCount) {
		this.counts = new Long[layerCount];
		Arrays.fill(this.counts, 0l);
	}

	/**
	 * 日期清单
	 */
	@Schema(description = "时间维度")
	private String dimDate;

	/**
	 * 维度值
	 */
	@Schema(description = "维度值")
	private String[] byValues;

	/**
	 * 漏斗层概览
	 */
	@Schema(description = "漏斗层概览")
	private List<FunnelLayerRow> steps = new ArrayList<>();

	/**
	 * 单层转化数
	 */
	@Schema(description = "最终转化数")
	private long convertedUser = 0l;

	/**
	 * 单层转化率
	 */
	@Schema(description = "最终转化率")
	private Float conversionRate = 0f;

	/**
	 * 漏斗层计数
	 */
	@JsonIgnore
	@Setter(lombok.AccessLevel.NONE)
	private Long[] counts;

	/**
	 * 将计数数组展开为层概览
	 * 
	 * @return this
	 */
	public FunnelRow unfold() {
		if (counts == null || counts.length == 0)
			return this;

		for (int i = 0; i < counts.length; i++) {
			FunnelLayerRow row = new FunnelLayerRow();
			row.setConvertedUser(counts[i]);
			if (i > 0) {
				row.setAllUser(counts[i - 1]);
			}else {
				row.setAllUser(counts[0]);
			}
			steps.add(row);
		}
		this.convertedUser = counts[counts.length - 1];
		this.conversionRate = convertedUser <= 0l ? 0f : convertedUser * 100f / counts[0];
		return this;
	}

}
