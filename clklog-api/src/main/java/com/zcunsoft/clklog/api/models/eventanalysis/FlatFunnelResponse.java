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
import java.util.Collection;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 简化的漏斗返回模型
 * 
 * @author cheng
 *
 */
@Getter
@Setter
public class FlatFunnelResponse implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * 日期清单
	 */
	@Schema(description = "日期清单")
	private Collection<String> dateList;

	/**
	 * 单行统计
	 */
	@Schema(description = "单行统计")
	private Collection<FunnelRow> rows;

	/**
	 * 漏斗层名称
	 */
	@Schema(description = "漏斗层名称")
	private List<String> eventNames;

	/**
	 * 维度
	 */
	@Schema(description = "维度")
	private List<String> byFields = new ArrayList<>();

	/**
	 * 维度值
	 */
	@Schema(description = "维度值")
	private Collection<String[]> byValuesList;

	/**
	 * 是否为部分内容
	 */
	@Schema(description = "是否为部分内容")
	private boolean partial = false;

}
