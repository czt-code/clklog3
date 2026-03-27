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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zcunsoft.clklog.sql.enums.FieldType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * 条件
 */
@Schema(description = "条件")
@Data
public class Condition {
	/**
	 * 条件字段
	 */
	@Schema(description = "条件字段，如存在.号，第一个.号前为事件id")
	private String field;

	/**
	 * 比较函数
	 */
	@Schema(description = "比较函数")
	private String function;

	/**
	 * 参数
	 */
	@Schema(description = "参数")
	private List<String> params = new ArrayList<>();

	/**
	 * 条件字段类型
	 */
	@Schema(description = "条件字段类型")
	private String fieldType;

	/**
	 * 条件字段数据类型
	 */
	@Schema(description = "条件字段数据类型")
	private String dataType;

	/**
	 * 维度
	 */
	@Setter(lombok.AccessLevel.NONE)
	@Getter(lombok.AccessLevel.NONE)
	@JsonIgnore
	private ByField property;

	/**
	 * 集合别名
	 */
	@JsonIgnore
	@Schema(description = "集合别名")
	private String collectionAlias;

	public ByField getProperty() {
		if (Objects.isNull(property) && field != null) {
			this.property = new ByField();
			this.property.setFieldType(dataType);
			if (FieldType.Event.getValue().equalsIgnoreCase(fieldType)) {
				this.property.setField(field);
			} else {
				String[] strArr = field.split("\\.");
				this.property.setField(strArr[strArr.length - 1]);

			}
		}
		return this.property;
	}

}
