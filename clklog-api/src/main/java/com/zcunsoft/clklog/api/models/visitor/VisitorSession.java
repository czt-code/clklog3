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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

@Schema(description = "用户会话")
@Data
public class VisitorSession {

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
	private String distinctId;

    /**
     * 访问时间
     */
    @Schema(description = "访问时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Timestamp firstTime;

    /**
     * 访问时长
     */
    @Schema(description = "访问时长")
    private Long visitTime = 0L;

    /**
     * 会话ID
     */
    @Schema(description = "会话ID")
    private String eventSessionId;

    /**
     * 浏览量(PV)
     */
    @Schema(description = "浏览量(PV)")
    private Long pv = 0L;

    /**
     * 来源网站
     */
    @Schema(description = "来源网站")
    private String sourcesite;

    @Schema(description = "搜索词")
    private String searchword;

    private List<VisitorSessionDetail> rows;
}
