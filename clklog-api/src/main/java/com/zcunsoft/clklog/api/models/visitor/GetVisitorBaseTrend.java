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

package com.zcunsoft.clklog.api.models.visitor;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


/**
 * 活跃用户周期信息.
 */
@Schema(description = "活跃用户周期信息")
@Data
public class GetVisitorBaseTrend {

    /**
     * 统计日期
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "统计日期")
    private String statTime;

    /**
     * 新用户
     */
    @Schema(description = "新用户")
    private Long newCount;

    /**
     * 老用户
     */
    @Schema(description = "老用户")
    private Long historyCount;

    /**
     * 用户数
     */
    @Schema(description = "用户数")
    private Long uvCount;

    /**
     * 回流访客
     */
    @Schema(description = "回流访客")
    private Long revisitCount;

    /**
     * 沉默访客
     */
    @Schema(description = "沉默访客")
    private Long silentCount;

    /**
     * 活跃用户
     */
    @Schema(description = "活跃用户")
    private Long activeCount;
}
