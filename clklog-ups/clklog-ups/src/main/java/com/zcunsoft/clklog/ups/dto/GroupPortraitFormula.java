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

package com.zcunsoft.clklog.ups.dto;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort.Order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zcunsoft.clklog.sql.models.Measure;

import lombok.Getter;
import lombok.Setter;

/**
 * 群画像分布公式模型
 * 
 * @author cheng
 *
 */
@Getter
@Setter
public class GroupPortraitFormula {

	/**
	 * 统计规则
	 */
	List<Measure> measures = new ArrayList<>();

	/**
	 * 提取行数
	 */
	@JsonIgnore
	int takes = 10;

	/**
	 * 排序规则
	 */
	@JsonIgnore
	List<Order> sort = new ArrayList<>();

}
