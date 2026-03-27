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

package com.zcunsoft.clklog.api.models.event;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonRawValue;

import org.apache.commons.lang3.StringUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 日志事件
 */
@Schema(description = "日志事件")
@Data
public class LogEventData {

	/**
	 * 触发时间
	 */
	@Schema(description = "触发时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Timestamp logTime;

	/**
	 * 用户ID
	 */
	@Schema(description = "用户ID")
	private String userId;

	/**
	 * 事件标识符
	 */
	@Schema(description = "事件标识符")
	private String eventName;

	/**
	 * 事件名称
	 */
	@Schema(description = "事件名称")
	private String eventDisplayName;

	/**
	 * 事件属性
	 */
	@Schema(description = "事件属性")
	private String eventProp;

	/**
	 * 用户属性
	 */
	@Schema(description = "用户属性")
	private String userProp;

	@JsonRawValue
	public String getEventProp() {
		return StringUtils.isBlank(this.eventProp) ? "{}" : this.eventProp;
	}

	@JsonRawValue
	public String getUserProp() {
		return StringUtils.isBlank(this.userProp) ? "{}" : this.userProp;
	}

}
