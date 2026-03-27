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

import io.swagger.v3.oas.annotations.media.Schema;

import java.sql.Timestamp;

/**
 * 用户群画像定义对象
 */
public class GroupPortraitDTO {
	@Schema(description = "ID主键", example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String id;
	/**
	 * 唯一标识
	 */
	@Schema(description = "唯一标识", example = "")
	private String name;

	/**
	 * 完整表名
	 */
	@Schema(description = "完整表名", example = "")
	private String tableName;
	/**
	 * 标签显示名
	 */
	@Schema(description = "标签显示名", example = "")
	private String displayName;
	private String projectName;
	/**
	 * 更新方式：手动、例行
	 */
	@Schema(description = "更新方式手动、例行", example = "例行")
	private String updateType;
	/**
	 * 天、周、月？
	 */
	@Schema(description = "执行周期天、周、月？", example = "天")
	private String frequency;
	private String frequencyValue;
	@Schema(description = "执行时间", example = "")
	private String frequencyTime;
	/**
	 * 手动类型 人数限制，json
	 */
	@Schema(description = "手动类型 人群返回数量限制配置，json", example = "{}")
	private String returnUserLimitSetting;
	/**
	 * 覆盖人数
	 */
	@Schema(description = "多层覆盖人数json", example = "")
	private String matchUserJson;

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
	 * 创建方式：群画像规则
	 */
	private String createType;
	/**
	 * 目标用户 计算规则
	 */
	@Schema(description = "对比用户画像计算规则JSON", example = "{}")
	private String formula;
	@Schema(description = "创建人", example = "")
	private String createBy;
	@Schema(description = "创建时间", example = "")
	private Timestamp createTime;
	@Schema(description = "是否是创建人", example = "")
	private boolean creator;
	@Schema(description = "更新时间", example = "")
	private Timestamp updateTime;

	public GroupPortraitDTO() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public String getFormula() {
		return formula;
	}

	public void setFormula(String formula) {
		this.formula = formula;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getReturnUserLimitSetting() {
		return returnUserLimitSetting;
	}

	public void setReturnUserLimitSetting(String returnUserLimitSetting) {
		this.returnUserLimitSetting = returnUserLimitSetting;
	}

	public String getMatchUserJson() {
		return matchUserJson;
	}

	public void setMatchUserJson(String matchUserJson) {
		this.matchUserJson = matchUserJson;
	}

	public String getCreateBy() {
		return createBy;
	}

	public void setCreateBy(String createBy) {
		this.createBy = createBy;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public boolean isCreator(){
		return creator;
	}

	public void setCreator(boolean creator) {
		this.creator = creator;
	}

	public Timestamp getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Timestamp updateTime) {
		this.updateTime = updateTime;
	}

	public String getTableName() {
		return tableName;
	}

	public void setTableName(String tableName) {
		this.tableName = tableName;
	}

	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}

	public String getProjectName() {
		return projectName;
	}

	public String getCreateType() {
		return createType;
	}

	public void setCreateType(String createType) {
		this.createType = createType;
	}
}
