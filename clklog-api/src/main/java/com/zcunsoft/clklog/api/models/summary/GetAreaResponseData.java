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

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "获取地域的响应")
@Data
public class GetAreaResponseData {

    /**
     * 国家
     */
    @Schema(description = "国家或地区")
    private String country;

    /**
     * 省份
     */
    @Schema(description = "省份")
    private String province;

    /**
     * 浏览量(PV)
     */
    @Schema(description = "浏览量(PV)")
    private Long pv = 0L;

    /**
     * 访问次数
     */
    @Schema(description = "访问次数")
    private Long visitCount = 0L;

    /**
     * 访客数(UV)
     */
    @Schema(description = "访客数(UV)")
    private Long uv = 0L;

    /**
     * 渠道
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "渠道")
    private String channel;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "浏览量占比")
    private Float pvRate = 0.0f;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "访问次数占比")
    private Float visitCountRate = 0.0f;


    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Schema(description = "访客数占比")
    private Float uvRate;


}
