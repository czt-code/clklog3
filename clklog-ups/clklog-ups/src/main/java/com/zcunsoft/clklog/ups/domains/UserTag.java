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

package com.zcunsoft.clklog.ups.domains;

import com.zcunsoft.clklog.ups.models.enums.JobFlagEnum;

import javax.persistence.Column;
import javax.persistence.Entity;
import java.sql.Timestamp;

/**
 * 标签定义
 */
@Entity(name = "user_tag")
public class UserTag extends BaseEntity {
	/**
	 * 唯一标识
	 */
	private String name;
	/**
	 * 完整表名
	 */
	private String tableName;
	/**
	 * 标签显示名
	 */
	private String displayName;

	/**
	 * 分类 categoryId： 活跃标签、用户属性、行为标签
	 */
	private String categoryId;

	/**
	 * 数据类型、值类型
	 */
	private String valueType;

	/**
	 * 标签值
	 */
	private String tagValue;
	/**
	 * 标签状态: 启用，暂停
	 */
	@Column(name = "`status`")
	private String status;
	/**
	 * 更新方式：手动、例行
	 */
	private String updateType;
	/**
	 * updateType是例行时执行job提交标记
	 * @see JobFlagEnum
	 */
	private Integer jobFlag;
	/**
	 * 天、周、月？
	 */
	private String frequency;
	/**
	 * 多个字逗号拼接
	 */
	private String frequencyValue;
	private String frequencyTime;
	/**
	 * 覆盖人数 match_user_count
	 */
	private Long matchUserCount;
	/**
	 * 最后执行的开始时间
	 */
	private Timestamp lastExecuteStartTime;
	/**
	 * 最后执行的结束时间
	 */
	private Timestamp lastExecuteEndTime;

	/**
	 * 最后执行的计算状态（成功，等待，计算中，延迟，失败）
	 */
	private String lastExecuteStatus;
	/**
	 * 创建方式：自定义标签值，基础指标值，首末次特征，事件偏好属性，行为分布结果，SQL计算结果
	 */
	private String createType;
	/**计算规则*/
	private String formula;
	private String projectName;
	/** 1已删除 0未删除 */
	private Integer delFlag;
	/**
	 * 备注
	 */
	private String description;


	public UserTag(){
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getTableName() {
		return tableName;
	}

	public void setTableName(String tableName) {
		this.tableName = tableName;
	}

	public String getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(String categoryId) {
		this.categoryId = categoryId;
	}

	public String getValueType() {
		return valueType;
	}

	public void setValueType(String valueType) {
		this.valueType = valueType;
	}

	public String getTagValue() {
		return tagValue;
	}

	public void setTagValue(String tagValue) {
		this.tagValue = tagValue;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getUpdateType() {
		return updateType;
	}

	public void setUpdateType(String updateType) {
		this.updateType = updateType;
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

	public Long getMatchUserCount() {
		return matchUserCount;
	}

	public void setMatchUserCount(Long matchUserCount) {
		this.matchUserCount = matchUserCount;
	}


	public Timestamp getLastExecuteStartTime() {
		return lastExecuteStartTime;
	}

	public void setLastExecuteStartTime(Timestamp lastExecuteStartTime) {
		this.lastExecuteStartTime = lastExecuteStartTime;
	}

	public Timestamp getLastExecuteEndTime() {
		return lastExecuteEndTime;
	}

	public void setLastExecuteEndTime(Timestamp lastExecuteEndTime) {
		this.lastExecuteEndTime = lastExecuteEndTime;
	}

	public String getLastExecuteStatus() {
		return lastExecuteStatus;
	}

	public void setLastExecuteStatus(String lastExecuteStatus) {
		this.lastExecuteStatus = lastExecuteStatus;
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

	public Integer getDelFlag() {
		return delFlag;
	}

	public void setDelFlag(Integer delFlag) {
		this.delFlag = delFlag;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public Integer getJobFlag() {
		return jobFlag;
	}

	public void setJobFlag(Integer jobFlag) {
		this.jobFlag = jobFlag;
	}

	public String getFrequencyValue() {
		return frequencyValue;
	}

	public void setFrequencyValue(String frequencyValue) {
		this.frequencyValue = frequencyValue;
	}
}
