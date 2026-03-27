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

import com.zcunsoft.clklog.api.models.summary.GetVisitUriRequest;
import com.zcunsoft.clklog.api.models.summary.GetVisitUriResponse;
import com.zcunsoft.clklog.api.models.visituri.*;
import com.zcunsoft.clklog.api.services.IVisituriService;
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
 * 受访页面分析
 */
@RestController
@RequestMapping(path = "visituri")
@Tag(name = "受访页面分析", description = "受访页面分析")
public class VisitUriController {

    @Resource
    IVisituriService visituriService;

    @Operation(summary = "获取Top10受访页面访问统计数据")
    @RequestMapping(path = "/getVisitUri", method = RequestMethod.POST)
    public GetVisitUriResponse getVisitUri(@Valid @RequestBody GetVisitUriRequest getVisitUriRequest, HttpServletRequest request) {
        return visituriService.getVisitUri(getVisitUriRequest);
    }


    @Operation(summary = "获取受访页面访问合计数据")
    @RequestMapping(path = "/getVisitUriTotal", method = RequestMethod.POST)
    public GetVisitUriTotalResponse getVisitUriTotal(@Valid @RequestBody GetVisitUriDetailRequest getVisitUriDetailRequest, HttpServletRequest request) {
        return visituriService.getVisitUriTotal(getVisitUriDetailRequest);
    }


    @Operation(summary = "分页获取受访页面访问统计数据")
    @RequestMapping(path = "/getVisitUriDetailList", method = RequestMethod.POST)
    public GetVisitUriDetailPageResponse getVisitUriDetailList(@Valid @RequestBody GetVisitUriDetailPageRequest getVisitUriDetailPageRequest, HttpServletRequest request) {
        return visituriService.getVisitUriDetailList(getVisitUriDetailPageRequest);
    }

    @Operation(summary = "获取受访页面访问树形统计数据")
    @RequestMapping(path = "/getVisitUriPathTreeTotal", method = RequestMethod.POST)
    public GetVisitUriPathTreeTotalResponse getVisitUriPathTreeTotal(@Valid @RequestBody GetVisitUriDetailRequest getVisitUriDetailRequest, HttpServletRequest request) {
        return visituriService.getVisitUriPathTreeTotal(getVisitUriDetailRequest);
    }

    @Operation(summary = "获取资源路径的Top10页面统计数据")
    @RequestMapping(path = "/getVisitUriListOfUriPath", method = RequestMethod.POST)
    public GetVisitUriListOfUriPathResponse getVisitUriListOfUriPath(@Valid @RequestBody GetVisitUriListOfUriPathRequest getVisitUriListOfUriPathRequest, HttpServletRequest request) {
        return visituriService.getVisitUriListOfUriPath(getVisitUriListOfUriPathRequest);
    }

    @Operation(summary = "获取单个受访页面访问统计数据")
    @RequestMapping(path = "/getVisitUriDetailTotal", method = RequestMethod.POST)
    public GetVisitUriTotalResponse getVisitUriDetailTotal(@Valid @RequestBody GetVisitUriDetailTotalRequest getVisitUriTrendRequest, HttpServletRequest request) {
        return visituriService.getVisitUriDetailTotal(getVisitUriTrendRequest);
    }

    @Operation(summary = "获取单个受访页面访问趋势数据")
    @RequestMapping(path = "/getVisitUriDetailTrend", method = RequestMethod.POST)
    public GetVisitUriDetailTrendResponse getVisitUriDetailTrend(@Valid @RequestBody GetVisitUriDetailTrendRequest getVisitUriTrendDetailRequest, HttpServletRequest request) {
        return visituriService.getVisitUriDetailTrend(getVisitUriTrendDetailRequest);
    }
}
