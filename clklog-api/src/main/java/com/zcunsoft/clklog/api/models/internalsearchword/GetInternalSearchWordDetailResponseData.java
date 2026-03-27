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

package com.zcunsoft.clklog.api.models.internalsearchword;

import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 获取搜索词详情的响应数据
 */
@Schema(description = "获取搜索词详情的响应")
@Data
public class GetInternalSearchWordDetailResponseData {

    /**
     * 搜索词总数
     */
    @Schema(description = "搜索词总数")
    private Long total;

    /**
     * 搜索词信息
     */
    @Schema(description = "搜索词信息")
    private List<FlowDetail> rows;
}
