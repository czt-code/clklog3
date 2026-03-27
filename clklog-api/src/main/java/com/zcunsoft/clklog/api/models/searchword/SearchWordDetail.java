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

package com.zcunsoft.clklog.api.models.searchword;

import com.zcunsoft.clklog.api.entity.clickhouse.BaseDetailbydate;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 搜索词信息
 */
@Schema(description = "搜索词信息")
@Data
@EqualsAndHashCode(callSuper=true)
public class SearchWordDetail extends BaseDetailbydate {


    /**
     * 搜索词
     */
    @Schema(description = "搜索词")
    private String searchword;

    /**
     * 浏览量占比
     */
    @Schema(description = "浏览量占比")
    private float pvRate;

    /**
     * 平均访问页数
     */
    @Schema(description = "平均访问页数")
    private float avgPv;

    /**
     * 平均访问时长
     */
    @Schema(description = "平均访问时长")
    private Long avgVisitTime = 0L;

    /**
     * 跳出率
     */
    @Schema(description = "跳出率")
    private float bounceRate;
}
