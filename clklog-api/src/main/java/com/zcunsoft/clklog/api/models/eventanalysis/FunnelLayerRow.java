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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zcunsoft.clklog.api.utils.RoundFloatSerializer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FunnelLayerRow implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 3652603395998903894L;

	/**
	 * 单层转化数
	 */
	@Schema(description = "单层转化数")
	private long convertedUser = 0;

	/**
	 * 单层转化中位时间
	 */
	@Schema(description = "单层转化中位时间")
	private Float medianConvertedTime = 0f;

	/**
	 * 上一层转化人数
	 */
	@JsonIgnore
	@Schema(description = "上一层转化人数")
	private long allUser = 0l;

	/**
	 * 单层转化率
	 *
	 * @return {@link Float }
	 */
	@Schema(description = "单层转化率")
	@JsonSerialize(using = RoundFloatSerializer.class)
	public Float getConversionRate() {
		return allUser == 0l ? 0f : convertedUser * 100f / allUser;
	}

	@Schema(description = "单层流失用户数")
	public long getWastageUser() {
		return allUser - convertedUser;
	}
}
