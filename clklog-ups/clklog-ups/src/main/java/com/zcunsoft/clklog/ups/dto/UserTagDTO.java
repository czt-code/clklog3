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

import java.sql.Timestamp;

/**
 * 标签定义
 */
public class UserTagDTO extends UserTagCommonDTO{
	/**
	 * 分类 categoryId： 活跃标签、用户属性、行为标签
	 */
	private String categoryId;
//	/**
//	 * 数据类型、值类型
//	 */
//	private String valueType;
	/**
	 * 标签值
	 */
	private String tagValue;
	/**
	 * 标签状态
	 */
	private String status;
	/**
	 * 更新方式：手动、例行
	 */
	private String updateType;
	/**
	 * 天、周、月？
	 */
	private String frequency;
	private String frequencyValue;
	private String frequencyTime;
	/**
	 * 覆盖人数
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

	private Timestamp createTime;
	private Timestamp updateTime;
	private String description;

	public UserTagDTO(){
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

	public String getFrequencyValue() {
		return frequencyValue;
	}

	public void setFrequencyValue(String frequencyValue) {
		this.frequencyValue = frequencyValue;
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

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public Timestamp getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Timestamp updateTime) {
		this.updateTime = updateTime;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}
