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

package com.zcunsoft.clklog.sysmgmt.models.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * 添加操作记录的请求
 */
@Schema(description = "添加操作记录的请求")
@Data
public class OperRecordAddModel {
	/**
	 * 操作时间
	 */
	@Schema(description = "操作时间", example = "2021-01-01 00:00:00")
	private Timestamp opertime;

	/**
	 * 操作用户
	 */
	@Schema(description = "操作用户", example = "admin")
	private String user;

	/**
	 * 操作行为
	 */
	@Schema(description = "操作行为", example = "登录")
	private String action;
}
