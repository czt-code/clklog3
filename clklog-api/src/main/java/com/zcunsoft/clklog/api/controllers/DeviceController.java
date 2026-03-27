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

package com.zcunsoft.clklog.api.controllers;


import com.zcunsoft.clklog.api.models.device.GetDeviceDetailPageRequest;
import com.zcunsoft.clklog.api.models.device.GetDeviceDetailPageResponse;
import com.zcunsoft.clklog.api.services.IReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 设备分析
 */
@RestController
@RequestMapping(path = "device")
@Tag(name = "设备分析", description = "设备分析")
public class DeviceController {

    @Resource
    IReportService reportService;

    @Operation(summary = "分页获取设备访问统计数据")
    @RequestMapping(path = "/getDeviceDetailList", method = RequestMethod.POST)
    public GetDeviceDetailPageResponse getDeviceDetailList(@Valid @RequestBody GetDeviceDetailPageRequest getDeviceDetailPageRequest, HttpServletRequest request) {
        return reportService.getDeviceDetailPageList(getDeviceDetailPageRequest);
    }
}
