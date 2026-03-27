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

package com.zcunsoft.clklog.ups.models.request;

import java.util.ArrayList;
import java.util.List;

import com.zcunsoft.clklog.ups.dto.SimpleOrder;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 群画像分布查询请求
 * 
 * @author cheng
 *
 */
@Schema(description = "群画像分布查询请求")
public class GroupPortraitDistributionQuery extends BaseIdModel {

	/**
	 * 提取行数
	 */
	@Schema(description = "提取记录数")
	private int takes = 10;

	/**
	 * 排序规则
	 */
	@Schema(description = "排序，仅支持第一个规则")
	private List<SimpleOrder> sort = new ArrayList<>();

	public int getTakes() {
		return takes;
	}

	public void setTakes(int takes) {
		this.takes = takes;
	}

	public List<SimpleOrder> getSort() {
		return sort;
	}

	public void setSort(List<SimpleOrder> sort) {
		this.sort = sort;
	}

}
