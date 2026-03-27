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

package com.zcunsoft.clklog.manage.models.project;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.sql.Timestamp;


public interface ProjectStatInterface {
    @Schema(description = "项目编码", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    String getProjectName();

    @Schema(description = "日志数量", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    Long getLogRecordCount();

    @Schema(description = "日志大小", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    Long getLogSpaceSize();

    @Schema(description = "日志天数", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    Integer getLogDays();

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")

    @Schema(description = "最新日志时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    Timestamp getLogLatestTime();

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")

    @Schema(description = "数据库表第一条记录时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    Timestamp getDbFirstTime();

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")

    @Schema(description = "数据库表最新记录时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    Timestamp getDbLatestTime();

    @Schema(description = "数据库表记录数", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    Long getDbRecordCount();

    @Schema(description = "数据库表占用空间大小", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
    Long getDbSpaceSize();
}
