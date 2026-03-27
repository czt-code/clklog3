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

package com.zcunsoft.clklog.api.poi;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 下载用户列表分析的请求
 */
@Schema(description = "下载用户列表分析的请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class DownloadUserListRequest extends DownloadBaseRequest {

	/**
	 * 下载列
	 */
	@Schema(description = "下载列", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"userId\",\"visitorType\",\"pv\",\"visitCount\",\"visitTime\",\"avgPv\",\"latestTime\"]")
	private List<String> cols;

	/**
	 * 用户ID
	 */
	@Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8609475f862bd2cc")
	private String userId;
}
