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

/**
 *
 */
package com.zcunsoft.clklog.manage.models.metaevent;

import com.alibaba.excel.util.BooleanUtils;
import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

@Data
public class MetaEvent {

	@Schema(description = "事件ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "eb029af8-0e24-47d4-b992-3b5284ce4fc8")
	private String metaEventId;

	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "clklog")
	private String projectName;

	@Schema(description = "事件名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "login")
	private String name;

	@Schema(description = "事件显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "登录")
	private String displayName;

	@Schema(description = "事件状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "启用/禁用")
	private String status;

	@Schema(description = "事件渠道", requiredMode = Schema.RequiredMode.REQUIRED, example = "Android/iOS等")
	private String channel;

	@Schema(description = "事件触发时机", requiredMode = Schema.RequiredMode.REQUIRED, example = "点击")
	private String triggerOpportunity;

	@Schema(description = "事件快照", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String snapshots;

	@Schema(description = "事件标签", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private List<String> tag;

	@Schema(description = "事件备注", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String remark;

	@Schema(description = "是否接受", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean isAccept;

	@Schema(description = "事件分组", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String groupName;

	@Schema(description = "事件排序", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1")
	private Integer orderNum;

	@Schema(description = "更新人", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "updater")
	private String updater;

	@Schema(description = "更新时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 12:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Timestamp updateTime;

	@Schema(description = "更新人", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "updater")
	private String creator;

	@Schema(description = "创建时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 12:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Timestamp createTime;

	/**
	 * 是否预置
	 */
	@Schema(description = "是否预置", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean isPreset;

	/**
	 * 是否展示
	 */
	@Schema(description = "是否展示", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean display;

	public Boolean getIsPreset() {
		return BooleanUtils.isTrue(this.isPreset);
	}

	public Boolean getDisplay() {
		return BooleanUtils.isTrue(this.display);
	}

}
