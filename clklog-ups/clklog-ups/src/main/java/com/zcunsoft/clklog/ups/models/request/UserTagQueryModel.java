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

@Schema(description = "标签信息查询类")
public class UserTagQueryModel extends PageBaseDTO {
    @Schema(description = "数据所属项目", requiredMode = Schema.RequiredMode.REQUIRED, example = "货清清")
    private String projectName;
    @Schema(description = "标签分类", example = "类型id")
    private String categoryId;
    @Schema(description = "标签状态", example = "启用")
    private String status;
    @Schema(description = "数据类型", example = "字符串")
    private String valueType;
    @Schema(description = "更新方式", example = "例行")
    private String updateType;
    @Schema(description = "最新版本计算时间start", example = "日期时间")
    private Timestamp startMatchTime;
    @Schema(description = "最新版本计算时间end", example = "日期时间")
    private Timestamp endMatchTime;
    /**
     * 自定义标签值，基础指标值，首末次特征，事件偏好属性，行为分布结果，SQL计算结果
     */
    @Schema(description = "创建方式", example = "自定义标签值")
    private String createType;
    @Schema(description = "标签名称或标识", example = "标签名称或标识")
    private String search;

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getValueType() {
        return valueType;
    }

    public void setValueType(String valueType) {
        this.valueType = valueType;
    }

    public String getUpdateType() {
        return updateType;
    }

    public void setUpdateType(String updateType) {
        this.updateType = updateType;
    }

    public Timestamp getStartMatchTime() {
        return startMatchTime;
    }

    public void setStartMatchTime(Timestamp startMatchTime) {
        this.startMatchTime = startMatchTime;
    }

    public Timestamp getEndMatchTime() {
        return endMatchTime;
    }

    public void setEndMatchTime(Timestamp endMatchTime) {
        this.endMatchTime = endMatchTime;
    }

    public String getCreateType() {
        return createType;
    }

    public void setCreateType(String createType) {
        this.createType = createType;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
}
