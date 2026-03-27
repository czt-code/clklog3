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
package com.zcunsoft.clklog.api.models;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 排序信息
 */
@Schema(description = "排序信息")
@Data
public class BaseSort  {
	 @Schema(description = "属性", requiredMode = Schema.RequiredMode.REQUIRED, example = "pv/visitCount/newUv/uv/ipCount/exitCount/entryCount/downPvCount/latestTime/bounceCount/searchword/avgVisitTime/avgPv/bounceRate/exitRate/visitTime")
	 private String sortName;

	 @Schema(description = "顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "desc/asc")
	 private String sortOrder;
}
