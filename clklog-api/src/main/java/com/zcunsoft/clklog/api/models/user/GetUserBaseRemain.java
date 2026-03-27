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

package com.zcunsoft.clklog.api.models.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.zcunsoft.clklog.api.models.visitor.GetVisitorBaseRemainData;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;


/**
 * 留存用户周期信息.
 */
@Schema(description = "留存用户周期信息")
@Data
public class GetUserBaseRemain {

    /**
     * 统计日期
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "统计日期")
    private String statTime;

    /**
     * 原始用户
     */
    @Schema(description = "原始用户")
    private Long rawUvCount = 0L;

    /**
     * 原始日期
     */
    @Schema(description = "原始日期")
    private String rawStatTime;

    /**
     * 留存用户周期基本信息列表.
     */
    @Schema(description = "留存用户周期基本信息列表")
    List<GetVisitorBaseRemainData> rows;
}
