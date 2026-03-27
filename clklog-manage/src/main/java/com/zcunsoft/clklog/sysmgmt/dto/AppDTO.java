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

package com.zcunsoft.clklog.sysmgmt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * 应用信息
 */
@Schema(description = "应用信息")
@Data
public class AppDTO {
    /**
     * 应用ID
     */
    @Schema(description = "应用ID", example = "72754fa3-040a-4177-8edb-2a2df81b7847")
    private String appId;

    /**
     * 应用名称
     */
    @Schema(description = "应用名称", example = "clklog")
    private String appName;

    /**
     * 应用URI
     */
    @Schema(description = "应用URI", example = "http://localhost:8080")
    private String uri;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2023-06-08")
    private Timestamp createtime;

    /**
     * modifytime
     */
    @Schema(description = "修改时间", example = "2023-11-10")
    private Timestamp modifytime;
}
