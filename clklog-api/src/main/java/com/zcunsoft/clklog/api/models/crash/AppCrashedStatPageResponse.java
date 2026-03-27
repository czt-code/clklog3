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

package com.zcunsoft.clklog.api.models.crash;

import java.util.List;

import com.zcunsoft.clklog.api.models.summary.GetCrashedResponseData;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页获取按渠道版本型号统计的响应.
 */
@Schema(description = "分页获取按渠道版本型号统计的响应")
@Data
public class AppCrashedStatPageResponse {

	/**
	 * 崩溃总数
	 */
	private Long total;

	/**
	 * 崩溃设备列表
	 */
	private List<GetCrashedResponseData> rows;
}
