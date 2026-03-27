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

package com.zcunsoft.clklog.sql.models;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.util.CollectionUtils;

import com.zcunsoft.clklog.sql.enums.RelationType;

/**
 * 子筛选
 */
@Schema(description = "子筛选")
@Data
public class BaseFilter {

	/**
	 * 条件
	 */
	@Schema(description = "条件")
	private List<Condition> conditions;

	/**
	 * 条件关系
	 */
	@Schema(description = "条件关系")
	private String relation;

	/**
	 * 初始化and类型的实力
	 * 
	 * @return
	 */
	public static BaseFilter and() {
		BaseFilter bf = new BaseFilter();
		bf.setRelation(RelationType.AND.name());
		bf.setConditions(new ArrayList<>());
		return bf;
	}

	/**
	 * 初始化or类型的实力
	 * 
	 * @return
	 */
	public static BaseFilter or() {
		BaseFilter bf = new BaseFilter();
		bf.setRelation(RelationType.OR.name());
		bf.setConditions(new ArrayList<>());
		return bf;
	}

	/**
	 * 子条件按事件分组
	 * 
	 * @return
	 */
	public Map<String, List<Condition>> simplify() {
		if (CollectionUtils.isEmpty(conditions)) {
			return new HashMap<>();
		}
		return conditions.stream().collect(Collectors.groupingBy(c -> c.getProperty().getEventName()));
	}

}
