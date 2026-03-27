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

import com.zcunsoft.clklog.sql.enums.FieldType;
import com.zcunsoft.clklog.sql.models.ByField;

/**
 * 维度元数据
 * 
 * @author cheng
 *
 */
public class DimMetadata {

	/**
	 * 维度类型
	 */
	private FieldType fieldType;

	/**
	 * 事件名称
	 */
	private String eventName;

	/**
	 * 漏斗层排序
	 * <p>
	 * 事件属性维度从1开始，0为用户维度
	 */
	private Integer layerIndex;

	/**
	 * 维度排序
	 */
	private Integer sortIndex;

	/**
	 * 属性名称
	 */
	private String propertyName;

	/**
	 * 属性类型
	 */
	private String propertyType;

	/**
	 * 字段别名
	 */
	private String alias;

//	private String distinctAlias;

	public String getAlias() {
		if (alias == null) {
//			alias = "dim_" + layerIndex + "_" + sortIndex;
			alias = "dim_" + sortIndex;
		}
		return alias;
	}

//	public String getDistinctAlias() {
//		if (distinctAlias == null) {
//			distinctAlias = FunnelSqlConstant.DIM_COMBINATION + "." + sortIndex;
//		}
//		return distinctAlias;
//	}

	public String getEventName() {
		return eventName;
	}

	public FieldType getFieldType() {
		return fieldType;
	}

	public Integer getLayerIndex() {
		return layerIndex;
	}

	public String getPropertyName() {
		return propertyName;
	}

	public String getPropertyType() {
		return propertyType;
	}

	public Integer getSortIndex() {
		return sortIndex;
	}

	public void setEventName(String eventName) {
		this.eventName = eventName;
	}

	public void setFieldType(FieldType fieldType) {
		this.fieldType = fieldType;
	}

	public void setLayerIndex(Integer layerIndex) {
		this.layerIndex = layerIndex;
	}

	public void setPropertyName(String propertyName) {
		this.propertyName = propertyName;
	}

	public void setPropertyType(String propertyType) {
		this.propertyType = propertyType;
	}

	public void setSortIndex(Integer sortIndex) {
		this.sortIndex = sortIndex;
	}

	public DimMetadata() {
	}

	/**
	 * 以维度请求模型初始化
	 * 
	 * @param byField    维度请求模型
	 * @param layerIndex 漏斗层排序
	 * @param sortIndex  维度排序
	 */
	public DimMetadata(ByField byField, int layerIndex, int sortIndex) {
		this.fieldType = FieldType.parse(byField.getFieldType());
		this.propertyName = byField.getPropertyName();
		this.eventName = byField.getEventName();
		// TODO: 参数需要数据类型
		this.propertyType = "String";
		this.layerIndex = layerIndex;
		this.sortIndex = sortIndex;
	}

}
