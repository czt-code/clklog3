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
import io.swagger.v3.oas.annotations.media.Schema;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.OneToMany;

import java.sql.Timestamp;
import java.util.List;

/**
 * 用户群画像
 */
@Entity(name = "user_group_portrait")
public class UserGroupPortrait extends BaseEntity {
	/**
	 *  唯一标识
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
	 * 创建方式：群画像规则
	 */
	private String createType;

	/**目标用户、对比用户 多层计算规则*/
	private String formula;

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
	 * 多层规则分别 覆盖人数结果
	 */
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

	private String projectName;
	/**
	 * updateType 是例行时执行job提交标记 1已提交，0未提交
	 * @see JobFlagEnum
	 */
	private Integer jobFlag;

	/** 1已删除 0未删除 */
	private Integer delFlag;
	/**
	 * 备注
	 */
	private String description;

	@OneToMany(mappedBy = "groupPortrait", cascade = CascadeType.ALL)
	private List<UserGroupPortraitInfo> groupPortraitInfos;
		
	public UserGroupPortrait(){
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public String getFormula() {
		return formula;
	}

	public void setFormula(String targetFormula) {
		this.formula = targetFormula;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getMatchUserJson() {
		return matchUserJson;
	}

	public void setMatchUserJson(String matchUserJson) {
		this.matchUserJson = matchUserJson;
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

	public String getReturnUserLimitSetting() {
		return returnUserLimitSetting;
	}

	public void setReturnUserLimitSetting(String returnUserLimitSetting) {
		this.returnUserLimitSetting = returnUserLimitSetting;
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

	public String getTableName() {
		return tableName;
	}

	public void setTableName(String tableName) {
		this.tableName = tableName;
	}

	public Integer getJobFlag() {
		return jobFlag;
	}

	public void setJobFlag(Integer jobFlag) {
		this.jobFlag = jobFlag;
	}

	public String getCreateType() {
		return createType;
	}

	public void setCreateType(String createType) {
		this.createType = createType;
	}

	public List<UserGroupPortraitInfo> getGroupPortraitInfos() {
		return groupPortraitInfos;
	}

	public void setGroupPortraitInfos(List<UserGroupPortraitInfo> groupPortraitInfos) {
		this.groupPortraitInfos = groupPortraitInfos;
	}
}
