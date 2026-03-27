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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.sql.Timestamp;


/**
 * 获取事件列表的请求
 */
@Schema(description = "获取事件列表的请求")
@Data
public class GetEventListPageRequest {

    /**
     * 页码
     */
    @Schema(description = "页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private int pageNum;

    /**
     * 页长
     */
    @Schema(description = "页长", requiredMode = Schema.RequiredMode.REQUIRED, example = "50")
    private int pageSize;

    /**
     * 项目编码
     */
    @Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
    @NotEmpty(message = "项目编码不能为空")
    private String projectName;

    /**
     * 事件名称
     */
    @Schema(description = "事件名称/事件标识符", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
    private String eventName;

    /**
     * 事件分组
     */
    @Schema(description = "事件分组", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
    private String groupName;

    /**
     * 开始日期
     */
    @Schema(description = "开始日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2023-06-08")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Timestamp startTime;

    /**
     * 结束日期
     */
    @Schema(description = "结束日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2023-06-10")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Timestamp endTime;

    /**
     * 排序属性
     */
    @Schema(description = "排序属性", requiredMode = Schema.RequiredMode.REQUIRED, example = "pv/uv")
	 private String sortName;

    /**
     * 顺序
     */
    @Schema(description = "顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "desc/asc")
	 private String sortOrder;
}
