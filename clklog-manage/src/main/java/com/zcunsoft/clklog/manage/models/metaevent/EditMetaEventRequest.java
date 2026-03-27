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

package com.zcunsoft.clklog.manage.models.metaevent;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.NotNull;

//import com.zcunsoft.clklog.manage.handlers.Status;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 编辑事件的请求
 */
@Data
public class EditMetaEventRequest {

	/**
	 * 事件ID
	 */
	@Schema(description = "事件ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "eb029af8-0e24-47d4-b992-3b5284ce4fc8")
    private String metaEventId;

	/**
	 * 项目编码
	 */
	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "clklog")
    private String projectName;

//	@Schema(description = "事件名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "login")
//	@NotNull(message = "事件名称必填")
//	@Pattern(regexp = "^[a-zA-Z][a-zA-Z0-9_]*[^_]$",message = "只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾")
//    private String name;

	/**
	 * 事件显示名称
	 */
	@Schema(description = "事件显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "登录")
	@NotNull(message = "事件显示名称必填")
    private String displayName;

//	// 由display替代，暂不可编辑
//	@Schema(description = "事件状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "启用/禁用")
//	@NotNull(message = "事件状态必填")
//	@Status
//    private String status;

	/**
	 * 事件渠道
	 */
	@Schema(description = "事件渠道", requiredMode = Schema.RequiredMode.REQUIRED, example = "Android/iOS等")
	@NotNull(message = "事件渠道必填")
    private String channel;

	/**
	 * 事件触发时机
	 */
	@Schema(description = "事件触发时机", requiredMode = Schema.RequiredMode.REQUIRED, example = "点击")
    private String triggerOpportunity;

	/**
	 * 事件快照
	 */
	@Schema(description = "事件快照", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    private String snapshots;

	/**
	 * 事件标签
	 */
	@Schema(description = "事件标签", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private List<String> tag = new ArrayList<String>();

	/**
	 * 事件备注
	 */
	@Schema(description = "事件备注", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    private String remark;

	/**
	 * 是否接受
	 */
	@Schema(description = "是否接受", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
    private Boolean isAccept;

	/**
	 * 事件分组
	 */
	@Schema(description = "事件分组", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    private String groupName;

	/**
	 * 事件序号
	 */
	@Schema(description = "事件序号", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1")
    private Integer orderNum;

	/**
	 * 属性ID集合
	 */
	@Schema(description = "属性ID集合", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"779d6be9-cdb2-4b01-9d8b-b0d7df475d58\",\"a1c91468-d8dd-4956-851f-66fb60590126\",\"eb029af8-0e24-47d4-b992-3b5284ce4fc8\"]")
	private List<String> propertyIds = new ArrayList<String>();

	/**
	 * 是否显示
	 */
	@Schema(description = "是否显示", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
    private Boolean display;

}
