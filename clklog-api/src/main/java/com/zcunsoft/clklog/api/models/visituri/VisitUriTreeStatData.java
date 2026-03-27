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

package com.zcunsoft.clklog.api.models.visituri;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "受访页面路径统计详情")
public class VisitUriTreeStatData {
    @Schema(description = "页面路径")
    private String uri;
    @Schema(description = "域名")
    private String host;
    @Schema(description = "相对路径")
    private String path;
    @Schema(description = "页面路径最后地址段")
    private String segment;
    @Schema(description = "子页面路径统计详情")
    private List<VisitUriTreeStatData> leafUri;

    @Schema(description = "统计信息")
    private VisitUriPathDetail detail;
}
