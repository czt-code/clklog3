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

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

import com.zcunsoft.clklog.common.model.ResponseBase;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.zcunsoft.clklog.api.models.event.GetEventDetailPageRequest;
import com.zcunsoft.clklog.api.models.event.GetEventDetailPageResponseData;
import com.zcunsoft.clklog.api.models.event.GetEventDetailTrendRequest;
import com.zcunsoft.clklog.api.models.event.GetEventDetailTrendResponse;
import com.zcunsoft.clklog.api.models.event.GetEventListPageRequest;
import com.zcunsoft.clklog.api.models.event.GetEventListPageResponse;
import com.zcunsoft.clklog.api.models.event.GetEventRequest;
import com.zcunsoft.clklog.api.models.event.GetLogEventPageRequest;
import com.zcunsoft.clklog.api.models.event.GetLogEventPageResponse;
import com.zcunsoft.clklog.api.models.event.LogPropertyResponse;
import com.zcunsoft.clklog.api.services.IEventService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 事件分析
 */
@RestController
@RequestMapping(path = "event")
@Tag(name = "事件分析", description = "事件分析")
public class EventController {

    @Resource
    IEventService eventService;

    @Operation(summary = "分页获取事件详情分析数据")
    @RequestMapping(path = "/getEventDetailList", method = RequestMethod.POST)
    public ResponseBase<GetEventDetailPageResponseData> getEventDetailList(@Valid @RequestBody GetEventDetailPageRequest getEventDetailPageRequest, HttpServletRequest request) {
        return ResponseBase.ok(eventService.getEventDetailList(getEventDetailPageRequest));
    }

    @Operation(summary = "获取事件详情趋势分析数据")
    @RequestMapping(path = "/getEventDetailTrend", method = RequestMethod.POST)
    public GetEventDetailTrendResponse getEventDetailTrend(@Valid @RequestBody GetEventDetailTrendRequest getEventDetailTrendRequest, HttpServletRequest request) {
        return eventService.getEventDetailTrend(getEventDetailTrendRequest);
    }

    @Operation(summary = "分页获取事件分析数据")
    @RequestMapping(path = "/getEventList", method = RequestMethod.POST)
    public GetEventListPageResponse getEventList(@Valid @RequestBody GetEventListPageRequest getEventListPageRequest, HttpServletRequest request) {
        return eventService.getEventList(getEventListPageRequest);
    }

    @Operation(summary = "获取事件属性清单")
    @RequestMapping(path = "/getEventPropertyList", method = RequestMethod.POST)
    public ResponseBase<LogPropertyResponse> getEventPropertyList(@Valid @RequestBody GetEventRequest request) {
        LogPropertyResponse resp = new LogPropertyResponse();
        resp.setEvent(eventService.getEventPropertyList(request.getProjectName(), request.getEventName()));
        resp.setUser(eventService.getUserPropertyList(request.getProjectName()));
        return ResponseBase.ok(resp);
    }

    @Operation(summary = "分页获取事件明细数据")
    @RequestMapping(path = "/getLogEventList", method = RequestMethod.POST)
    public GetLogEventPageResponse getLogEventList(@Valid @RequestBody GetLogEventPageRequest getLogEventPageRequest, HttpServletRequest request) {
        return eventService.getLogEventList(getLogEventPageRequest);
    }

}
