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

import com.zcunsoft.clklog.ups.models.enums.TagRunStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.sql.Timestamp;

@Schema(description = "标签计算结果更新参数类")
public class UserTagRunStatusModel {
	@Schema(description = "数据id", requiredMode = Schema.RequiredMode.REQUIRED, example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String id;
	@Schema(description = "最后执行的开始时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2025-01-15")
	private Timestamp lastExecuteStartTime;
	@Schema(description = "最后执行的结束时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2025-01-15")
	private Timestamp lastExecuteEndTime;
	/**
	 * 最后执行的计算状态（成功，等待，计算中，延迟，失败）
	 * @see TagRunStatus
	 */
	@Schema(description = "最后执行的计算状态（成功，等待，计算中，延迟，失败）", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "成功")
	private String lastExecuteStatus;
	@Schema(description = "覆盖人数", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1")
	private Long matchUserCount;
	@Schema(description = "多层覆盖人数", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1")
	private String matchUserJson;

	public UserTagRunStatusModel(String id, Timestamp lastExecuteStartTime, Timestamp lastExecuteEndTime, String lastExecuteStatus, Long matchUserCount) {
		this.id = id;
		this.lastExecuteStartTime = lastExecuteStartTime;
		this.lastExecuteEndTime = lastExecuteEndTime;
		this.lastExecuteStatus = lastExecuteStatus;
		this.matchUserCount = matchUserCount;
	}

	public UserTagRunStatusModel(String id, Timestamp lastExecuteStartTime, Timestamp lastExecuteEndTime, String lastExecuteStatus, Long matchUserCount, String matchUserJson) {
		this.id = id;
		this.lastExecuteStartTime = lastExecuteStartTime;
		this.lastExecuteEndTime = lastExecuteEndTime;
		this.lastExecuteStatus = lastExecuteStatus;
		this.matchUserJson = matchUserJson;
	}

	public UserTagRunStatusModel() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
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

	public Long getMatchUserCount() {
		return matchUserCount;
	}

	public void setMatchUserCount(Long matchUserCount) {
		this.matchUserCount = matchUserCount;
	}

	public String getMatchUserJson() {
		return matchUserJson;
	}

	public void setMatchUserJson(String matchUserJson) {
		this.matchUserJson = matchUserJson;
	}
}
