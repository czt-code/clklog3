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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;

/**
 * 操作记录视图类
 */
@Schema(description = "操作记录视图类")
@Data
public class OperRecordDTO {
    @Schema(description = "ID", example = "72754fa3-040a-4177-8edb-2a2df81b7847")
    private int id;

    /**
     * 操作时间
     */
    @Schema(description = "操作时间", example = "2024-05-21 10:57:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Timestamp opertime;

    /**
     * 操作用户
     */
    @Schema(description = "操作用户", example = "admin")
    private String user;

    /**
     * 操作
     */
    @Schema(description = "操作", example = "登录")
    private String action;

}
