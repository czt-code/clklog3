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

package com.zcunsoft.clklog.api.entity.ck;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 崩溃日志
 */
@Entity
@Data
@DiscriminatorValue("AppCrashed")
@EqualsAndHashCode(callSuper = false)
public class LogAppCrashed extends LogAnalysis {

	/**
	 * app版本
	 */
	@Schema(description = "app版本")
	private String appVersion;

	/**
	 * 操作系统
	 */
	@Schema(description = "操作系统")
	private String os;

	/**
	 * 操作系统版本
	 */
	@Column
	private String osVersion;

	/**
	 * 设备型号
	 */
	@Column
	private String model;

	/**
	 * 崩溃原因
	 */
	@Column
	private String appCrashedReason;

	/**
	 * 会话ID
	 */
	@Column
	private String eventSessionId;

}
