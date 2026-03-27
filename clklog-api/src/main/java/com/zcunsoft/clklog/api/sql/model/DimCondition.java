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

package com.zcunsoft.clklog.api.sql.model;

import java.util.HashMap;
import java.util.Map;

/**
 * 维度条件
 * 
 * @author cheng
 *
 */
public class DimCondition {

	public DimCondition(int index) {
		this.index = index;
	}

	/**
	 * 条件语句字典
	 * <p>
	 * key为事件名
	 */
	private Map<String, String> conditionMap = new HashMap<>();

	/**
	 * 维度值字典
	 * <p>
	 * key为alias
	 */
	private Map<String, Object> paramMap = new HashMap<>();

	/**
	 * 维度索引
	 */
	private int index;

	public Map<String, String> getConditionMap() {
		return conditionMap;
	}

	public Map<String, Object> getParamMap() {
		return paramMap;
	}

	public int getIndex() {
		return index;
	}

	public String[] getValues() {
		return paramMap.values().stream().map(v -> v == null ? "-" : v.toString()).toArray(String[]::new);
	}

}
