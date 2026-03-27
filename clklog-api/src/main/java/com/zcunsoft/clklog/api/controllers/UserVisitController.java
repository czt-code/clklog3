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

import com.zcunsoft.clklog.api.models.uservisit.GetUserPvbydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserLatestTimebydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitRequest;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitTimebydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitUribydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitbydateResponse;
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
 * 忠诚度分析
 */
@RestController
@RequestMapping(path = "uservisit")
@Tag(name = "忠诚度分析", description = "忠诚度分析")
public class UserVisitController {
    @Resource
    IReportService reportService;


    @Operation(summary = "获取各访问页数区间内的访客数")
    @RequestMapping(path = "/getUserPv", method = RequestMethod.POST)
    public GetUserPvbydateResponse getUserPv(@Valid @RequestBody GetUserVisitRequest getUserVisitRequest, HttpServletRequest request) {
    	return reportService.getUserPv(getUserVisitRequest);
    }

    @Operation(summary = "获取各访问次数区间内的访客数")
    @RequestMapping(path = "/getUserVisit", method = RequestMethod.POST)
    public GetUserVisitbydateResponse getUserVisit(@Valid @RequestBody GetUserVisitRequest getUserVisitRequest, HttpServletRequest request) {
    	return reportService.getUserVisit(getUserVisitRequest);
    }

    @Operation(summary = "获取各访问时长区间内的访客数")
    @RequestMapping(path = "/getUserVisitTime", method = RequestMethod.POST)
    public GetUserVisitTimebydateResponse getUserVisitTime(@Valid @RequestBody GetUserVisitRequest getUserVisitRequest, HttpServletRequest request) {
    	return reportService.getUserVisitTime(getUserVisitRequest);
    }

    @Operation(summary = "获取上次访问时间区间内的访客数")
    @RequestMapping(path = "/getUserLatestTime", method = RequestMethod.POST)
    public GetUserLatestTimebydateResponse getUserLatestTime(@Valid @RequestBody GetUserVisitRequest getUserVisitRequest, HttpServletRequest request) {
    	return reportService.getUserLatestTime(getUserVisitRequest);
    }


    @Operation(summary = "获取访问深度访客数")
    @RequestMapping(path = "/getUserVisitUri", method = RequestMethod.POST)
    public GetUserVisitUribydateResponse getUserVisitUri(@Valid @RequestBody GetUserVisitRequest getUserVisitRequest, HttpServletRequest request) {
    	return reportService.getUserVisitUri(getUserVisitRequest);
    }

}
