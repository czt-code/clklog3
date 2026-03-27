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

package com.zcunsoft.clklog.api.models.event;

import java.sql.Timestamp;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;


/**
 * 事件流量趋势
 */
@Schema(description = "事件流量趋势")
@Data
public class EventDetailTrend {

    /**
     * 统计日期
     */
    @Schema(description = "统计日期")
    private Timestamp statDate;

    /**
     * 点击次数
     */
    @Schema(description = "点击次数")
    private Long pv = 0L;

    /**
     * 用户数
     */
    @Schema(description = "用户数")
    private Long uv = 0L;

    /**
     * 平均访问页数
     */
    @Schema(description = "人均次数")
    private float avgPv;
}
