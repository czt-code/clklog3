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

package com.zcunsoft.clklog.ups.sql;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zcunsoft.clklog.ups.models.enums.TagRuleType;
import com.zcunsoft.clklog.ups.models.rules.CustomTaggingLayer;

@Component
public class TaggingSqlDirector {

	private ObjectMapper mapper;

	public TaggingSqlDirector(ObjectMapper mapper) {
		this.mapper = mapper;
	}

	public TaggingSqlBuilder init(TagRuleType trt, String formula) {
		switch (trt) {
		case 自定义标签值:
		case 自定义规则: {
			List<CustomTaggingLayer> layers = new ArrayList<>();
			try {
				layers = mapper.readValue(formula, new TypeReference<List<CustomTaggingLayer>>() {
				});
			} catch (JsonProcessingException e) {
				throw new IllegalArgumentException("标签规则解析错误");
			}
			return CustomTaggingSqlBuilder.from(layers).exclusive();
		}
		case 群画像规则: {
			List<CustomTaggingLayer> layers = new ArrayList<>();
			try {
				layers = mapper.readValue(formula, new TypeReference<List<CustomTaggingLayer>>() {
				});
			} catch (JsonProcessingException e) {
				throw new IllegalArgumentException("标签规则解析错误");
			}
			return CustomTaggingSqlBuilder.from(layers);
		}
		case 基础指标值:
			return null;
		case 首次末次特征:
			return null;
		case 事件偏好属性:
			return null;
		case 行为分布结果:
			return null;
		default:
			return null;
		}
	}

}
