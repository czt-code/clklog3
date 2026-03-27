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

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Setter;

/**
 * 维度
 */
@Schema(description = "维度")
@Data
public class ByField {
	/**
	 * 维度字段
	 */
	@Schema(description = "维度字段")
	private String field;

	/**
	 * 维度字段类型
	 */
	@Schema(description = "维度字段类型")
	private String fieldType;

	/**
	 * 漏斗组装后提取的别名
	 */
	@JsonIgnore
	private String alias;

	/**
	 * 事件名
	 */
	@JsonIgnore
	@Setter(lombok.AccessLevel.NONE)
	private String eventName;

	/**
	 * 属性名
	 */
	@JsonIgnore
	@Setter(lombok.AccessLevel.NONE)
	private String propertyName;

	public String getEventName() {
		if (Objects.isNull(eventName)) {
			init();
		}
		return eventName;
	}

	public String getPropertyName() {
		if (Objects.isNull(propertyName)) {
			init();
		}
		return propertyName;
	}

	private void init() {
		int firstIndexOfPoint = 0;
		if ((firstIndexOfPoint = field.indexOf(".")) > 0) {
			this.eventName = field.substring(0, firstIndexOfPoint);
			this.propertyName = field.substring(firstIndexOfPoint + 1);
		} else {
			this.eventName = "";
			this.propertyName = field;
		}
	}

}
