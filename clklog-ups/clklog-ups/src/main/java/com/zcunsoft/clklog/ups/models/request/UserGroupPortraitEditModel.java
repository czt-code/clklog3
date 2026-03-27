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
 * 用户分群编辑参数类
 */
@Schema(description = "用户群画像编辑参数类")
public class UserGroupPortraitEditModel {
	@Schema(description = "数据id", requiredMode = Schema.RequiredMode.REQUIRED, example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String id;
	/**
	 * 更新方式：手动、例行
	 */
	@Schema(description = "更新方式(手动、例行)", requiredMode = Schema.RequiredMode.REQUIRED, example = "例行")
	private String updateType;
	@Schema(description = "例行的周期", example = "天、周、月")
	private String frequency;
	@Schema(description = "例行周期的值", example = "1,3,5,7")
	private String frequencyValue;
	@Schema(description = "例行的时间点", example = "20:30:00")
	private String frequencyTime;
	/**
	 * 手动类型 人数限制，json
	 */
	@Schema(description = "手动类型的人群返回数量限制配置", example = "转json字符串")
	private String returnUserLimitSetting;

	public UserGroupPortraitEditModel(){
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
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

	public String getReturnUserLimitSetting() {
		return returnUserLimitSetting;
	}

	public void setReturnUserLimitSetting(String returnUserLimitSetting) {
		this.returnUserLimitSetting = returnUserLimitSetting;
	}

	public String getFrequencyValue() {
		return frequencyValue;
	}

	public void setFrequencyValue(String frequencyValue) {
		this.frequencyValue = frequencyValue;
	}
}
