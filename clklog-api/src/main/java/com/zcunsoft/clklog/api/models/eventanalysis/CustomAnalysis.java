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

import java.sql.Timestamp;
import java.util.List;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zcunsoft.clklog.api.handlers.IDimensionType;
import com.zcunsoft.clklog.sql.models.ByField;
import com.zcunsoft.clklog.sql.models.Filter;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 事件自定义分析请求
 */
@Schema(description = "事件自定义分析请求")
@Data
public class CustomAnalysis {

    /**
     * 维度
     */
    @Schema(description = "维度")
    private List<ByField> byFields;

    /**
     * 筛选条件
     */
    @Schema(description = "筛选条件")
    private Filter filter;

    /**
     * 指标
     */
    @Schema(description = "指标")
    @NotNull
    private List<Measure> measures;

    /**
     * 统计开始日期
     */
    @Schema(description = "统计开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @NotNull
    private Timestamp startDate;

    /**
     * 统计结束日期
     */
    @Schema(description = "统计结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @NotNull
    private Timestamp endDate;

    /**
     * 统计时间类型
     */
    @Schema(description = "统计时间类型")
    @NotEmpty(message = "统计时间类型不能为空")
    @IDimensionType
    private String dataType;

    /**
     * 项目编码
     */
    @Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
    @NotEmpty(message = "项目编码不能为空")
    private String projectName;
}
