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

import lombok.Data;

import java.util.List;

/**
 * 事件自定义分析Sql
 */
@Data
public class CustomAnalysisSql {

    /**
     * Sql
     */
    private String sql;

    /**
     * 合计Sql
     */
    private String rollupSql;

    /**
     * sery列表
     */
    private List<String> series;

    /**
     * 指标列表
     */
    private List<String> measureColumn;

    /**
     * 维度列表
     */
    private List<String> byFieldColumn;
}
