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

import java.util.List;

/**
 * 带总数的列表
 */
@Schema(description = "带总数的列表")
public class ListWithTotalCount<T> {
    /**
     * 总数
     */
    @Schema(description = "总数", example = "10")
    private final int total;

    /**
     * 数据
     */
    @Schema(description = "数据")
    private final List<T> rows;

    public ListWithTotalCount(List<T> rows, int total) {
        this.rows = rows;
        this.total = total;
    }

    public int getTotal() {
        return total;
    }

    public List<T> getRows() {
        return rows;
    }
}
