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

package com.zcunsoft.clklog.api.models.summary;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "获取Top10受访页面的响应数据")
@Data
public class GetVisitUriResponseData {

    /**
     * 受访页面
     */
    @Schema(description = "受访页面")
    private String uri;

    @Schema(description = "标题")
    private String title;

    /**
     * 浏览量(PV)
     */
    @Schema(description = "浏览量(PV)")
    private Long pv = 0L;

    /**
     * 占比
     */
    @Schema(description = "浏览量占比")
    private float percent;

    /**
     * 渠道
     */
    @Schema(description = "渠道")
    private String channel;
}
