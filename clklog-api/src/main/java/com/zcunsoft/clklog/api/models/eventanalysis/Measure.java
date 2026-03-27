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

package com.zcunsoft.clklog.api.models.eventanalysis;

import com.zcunsoft.clklog.sql.models.Filter;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 指标
 */
@Schema(description = "指标")
@Data
@NoArgsConstructor
public class Measure {
    /**
     * 事件名
     */
    @Schema(description = "事件名")
    private String eventName;

    /**
     * 聚合类型
     */
    @Schema(description = "聚合类型")
    private String aggregator;

    /**
     * 默认指标名
     */
    @Schema(description = "默认指标名")
    private String defaultMeasureName;

    /**
     * 指标名
     */
    @Schema(description = "指标名")
    private String name;

    /**
     * 类型
     */
    @Schema(description = "类型")
    private String type;

    /**
     * 筛选
     */
    @Schema(description = "筛选")
    private Filter filter;

    /**
     * 字段
     */
    @Schema(description = "字段")
    private String field;

    /**
     * 字段类型
     */
    @Schema(description = "字段类型")
    private String fieldType;
}
