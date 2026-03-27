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
 * 群画像信息定义对象
 */
public class GroupPortraitContrastDTO {
	@Schema(description = "ID主键", example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String id;

	@Schema(description = "显示名称", example = "")
	private String displayName;

	@Schema(description = "计算规则JSON", example = "{}")
	private String formula;

	@Schema(description = "排序", example = "1")
	private Integer orderNo;

	@Schema(description = "创建时间", example = "")
	private Timestamp createTime;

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
	@Schema(description = "覆盖人数", example = "")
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


	public GroupPortraitContrastDTO() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getFormula() {
		return formula;
	}

	public void setFormula(String formula) {
		this.formula = formula;
	}

	public Integer getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(Integer orderNo) {
		this.orderNo = orderNo;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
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
}
