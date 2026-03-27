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
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zcunsoft.clklog.api.utils.RoundFloatSerializer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 漏斗上一层结果
 */
@Getter
@Setter
public class FunnelLayerReport implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 4878378211862880062L;

	/**
	 * 事件名称
	 */
	@Schema(description = "事件名称")
	private String eventName;

	/**
	 * 单层转化数
	 */
	@Schema(description = "单层转化数")
	private long convertedUser = 0;

	/**
	 * 上一层转化人数
	 */
	@JsonIgnore
	private long lastConvertedUser = 0;

	/**
	 * 维度拆分
	 */
	@Schema(description = "维度拆分")
	private List<FunnelLayerRow> rows = new ArrayList<>();

	/**
	 * 单层转化率
	 *
	 * @return {@link Float }
	 */
	@Schema(description = "单层转化率")
	@JsonSerialize(using = RoundFloatSerializer.class)
	public Float getConversionRate() {
		return lastConvertedUser <= 0 ? 0f : convertedUser * 100f / lastConvertedUser;
	}

}
