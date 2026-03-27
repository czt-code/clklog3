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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 标签定义
 */
@Schema(description = "标签新增参数类")
public class UserTagAddModel {
	/**
	 * 唯一标识
	 */
	@Schema(description = "唯一标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "tag_xxx")
	private String name;

	@Schema(description = "标签显示名", requiredMode = Schema.RequiredMode.REQUIRED, example = "用户行为统计标签")
	private String displayName;

	/**
	 * 分类 categoryId： 活跃标签、用户属性、行为标签
	 */
	@Schema(description = "分类categoryId", example = "categoryId")
	private String categoryId;

	/**
	 * 备注
	 * */
	@Schema(description = "备注", example = "备注")
	private String description;
	/**
	 * 数据类型、值类型
	 */
	@Schema(description = "数据类型、值类型", example = "String")
	private String valueType;
	/**
	 * 标签值
	 */
	@Schema(description = "标签值", example = "XXX标签500，ZZ标签200")
	private String tagValue;
	/**
	 * 更新方式：手动、例行
	 */
	@Schema(description = "更新方式", example = "例行")
	private String updateType;
	@Schema(description = "例行的周期", example = "天、周、月")
	private String frequency;
	@Schema(description = "例行周期的值", example = "1,3,5,7")
	private String frequencyValue;
	@Schema(description = "例行的时间点", example = "20:30:00")
	private String frequencyTime;
	/**
	 * 创建方式：自定义标签值，基础指标值，首末次特征，事件偏好属性，行为分布结果，SQL计算结果
	 */
	@Schema(description = "创建方式", example = "自定义标签值")
	private String createType;
	/**
	 * 计算规则
	 * */
	@Schema(description = "计算规则", example = "JSON规则{\"x\":\"bb\"}")
	private String formula;
	@Schema(description = "数据所属项目", requiredMode = Schema.RequiredMode.REQUIRED, example = "货清清")
	private String projectName;


	public UserTagAddModel(){
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(String categoryId) {
		this.categoryId = categoryId;
	}

	public String getTagValue() {
		return tagValue;
	}

	public void setTagValue(String tagValue) {
		this.tagValue = tagValue;
	}

	public String getUpdateType() {
		return updateType;
	}

	public void setUpdateType(String updateType) {
		this.updateType = updateType;
	}

	public String getCreateType() {
		return createType;
	}

	public void setCreateType(String createType) {
		this.createType = createType;
	}

	public String getFormula() {
		return formula;
	}

	public void setFormula(String formula) {
		this.formula = formula;
	}

	public String getProjectName() {
		return projectName;
	}

	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getFrequency() {
		return frequency;
	}

	public void setFrequency(String frequency) {
		this.frequency = frequency;
	}

	public String getFrequencyTime() {
		return frequencyTime;
	}

	public void setFrequencyTime(String frequencyTime) {
		this.frequencyTime = frequencyTime;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getValueType() {
		return valueType;
	}

	public void setValueType(String valueType) {
		this.valueType = valueType;
	}

	public String getFrequencyValue() {
		return frequencyValue;
	}

	public void setFrequencyValue(String frequencyValue) {
		this.frequencyValue = frequencyValue;
	}
}
