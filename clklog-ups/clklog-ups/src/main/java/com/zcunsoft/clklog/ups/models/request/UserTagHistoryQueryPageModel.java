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

package com.zcunsoft.clklog.ups.models.request;

import com.zcunsoft.clklog.ups.dto.PageBaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.sql.Timestamp;

@Schema(description = "标签历史分页查询类")
public class UserTagHistoryQueryPageModel extends PageBaseDTO{
    @Schema(description = "数据所属项目", requiredMode = Schema.RequiredMode.REQUIRED, example = "货清清")
    private String projectName;
    @Schema(description = "标签/分群ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "ff80808193bf39050193d77ff8ae0000")
    private String id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "ff80808193bf39050193d77ff8ae0000")
    private String userId;
    @Schema(description = "过滤时间start",requiredMode = Schema.RequiredMode.REQUIRED, example = "2024-12-13")
    private Timestamp startTime;
    @Schema(description = "过滤时间end",requiredMode = Schema.RequiredMode.REQUIRED, example = "2024-12-19")
    private Timestamp endTime;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Timestamp getStartTime() {
        return startTime;
    }

    public void setStartTime(Timestamp startTime) {
        this.startTime = startTime;
    }

    public Timestamp getEndTime() {
        return endTime;
    }

    public void setEndTime(Timestamp endTime) {
        this.endTime = endTime;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
}
