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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 分页获取事件详情的响应数据
 */
@Schema(description = "分页获取事件详情的响应数据")
@Data
public class GetEventDetailPageResponseData {

    /**
     * 事情总数
     */
    private Long total;

    /**
     * 事件信息
     */
    private List<EventPropertySim> heads;

    /**
     * 事件详情列表
     */
    private List<EventDetail> rows;
}
