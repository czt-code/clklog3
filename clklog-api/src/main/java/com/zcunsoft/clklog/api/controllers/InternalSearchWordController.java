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

import com.zcunsoft.clklog.api.models.internalsearchword.GetInternalSearchWordDetailRequest;
import com.zcunsoft.clklog.api.models.internalsearchword.GetInternalSearchWordDetailResponse;
import com.zcunsoft.clklog.api.models.summary.GetSearchWordRequest;
import com.zcunsoft.clklog.api.models.summary.GetSearchWordResponse;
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
 * 站内搜索词分析
 */
@RestController
@RequestMapping(path = "internalsearchword")
@Tag(name = "站内搜索词分析", description = "站内搜索词分析")
public class InternalSearchWordController {
    @Resource
    IReportService reportService;

    @Operation(summary = "获取Top10搜索词访问统计数据")
    @RequestMapping(path = "/getInternalSearchWordTop10", method = RequestMethod.POST)
    public GetSearchWordResponse getInternalSearchWordTop10(@Valid @RequestBody GetSearchWordRequest getSearchWordRequest, HttpServletRequest request) {
       return reportService.getInternalSearchWordTop10(getSearchWordRequest);
    }

    @Operation(summary = "获取搜索词访问统计数据")
    @RequestMapping(path = "/getInternalSearchWordDetail", method = RequestMethod.POST)
    public GetInternalSearchWordDetailResponse getInternalSearchWordDetail(@Valid @RequestBody GetInternalSearchWordDetailRequest getInternalSearchWordDetailRequest, HttpServletRequest request) {
        return reportService.getInternalSearchWordDetail(getInternalSearchWordDetailRequest);
    }
}
