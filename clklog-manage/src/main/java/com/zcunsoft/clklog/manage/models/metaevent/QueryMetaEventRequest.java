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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 获取事件列表的请求
 */
@Data
public class QueryMetaEventRequest {
	/**
	 * 页码
	 */
	@Schema(description = "页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	private int pageNum;

	/**
	 * 页长
	 */
	@Schema(description = "页长", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
	private int pageSize;

	/**
	 * 项目编码
	 */
	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "clklog")
	private String projectName;

	/**
	 * 事件状态
	 */
	@Schema(description = "事件状态", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "启用/禁用")
	@Deprecated
	private String status;

	/**
	 * 事件标签
	 */
	@Schema(description = "事件标签", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String tag;

	/**
	 * 是否接收
	 */
	@Schema(description = "是否接收", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true")
	private Boolean isAccept;

	/**
	 * 事件分组
	 */
	@Schema(description = "事件分组", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String groupName;

	/**
	 * 事件名称/标识符
	 */
	@Schema(description = "事件名称/标识符", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String name;

	/**
	 * 事件渠道
	 */
	@Schema(description = "事件渠道", requiredMode = Schema.RequiredMode.REQUIRED, example = "Android/iOS等")
	private String channel;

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

	/**
	 * 属性
	 */
	@Schema(description = "属性", requiredMode = Schema.RequiredMode.REQUIRED, example = "orderNum/createTime")
	private String sortName;

	/**
	 * 顺序
	 */
	@Schema(description = "顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "desc/asc")
	private String sortOrder;
}
