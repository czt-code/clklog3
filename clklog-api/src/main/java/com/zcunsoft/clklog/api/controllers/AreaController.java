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

import com.zcunsoft.clklog.api.models.area.GetAreaDetailCityRequest;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailCityResponse;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailComparePageRequest;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailComparePageResponse;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailPageRequest;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailPageResponse;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailRequest;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailTotalResponse;
import com.zcunsoft.clklog.api.models.summary.GetAreaRequest;
import com.zcunsoft.clklog.api.models.summary.GetAreaResponse;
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
 * 地域分析
 */
@RestController
@RequestMapping(path = "area")
@Tag(name = "地域分析", description = "地域分析")
public class AreaController {

    @Resource
    IReportService reportService;

    @Operation(summary = "获取地域访问统计数据")
    @RequestMapping(path = "/getArea", method = RequestMethod.POST)
    public GetAreaResponse getArea(@Valid @RequestBody GetAreaRequest getAreaRequest, HttpServletRequest request) {
        return reportService.getArea(getAreaRequest);
    }

    @Operation(summary = "分页获取按省访问统计数据")
    @RequestMapping(path = "/getAreaDetailList", method = RequestMethod.POST)
    public GetAreaDetailPageResponse getAreaDetailList(@Valid @RequestBody GetAreaDetailPageRequest getAreaDetailPageRequest, HttpServletRequest request) {
        return reportService.getAreaDetailList(getAreaDetailPageRequest);
    }

    @Operation(summary = "分页获取按国家访问统计数据")
    @RequestMapping(path = "/getAreaDetailCountryList", method = RequestMethod.POST)
    public GetAreaDetailPageResponse getCountryDetailList(@Valid @RequestBody GetAreaDetailPageRequest getAreaDetailPageRequest, HttpServletRequest request) {
        return reportService.getCountryDetailList(getAreaDetailPageRequest);
    }

    @Operation(summary = "获取地域访问合计数据")
    @RequestMapping(path = "/getAreaDetailTotal", method = RequestMethod.POST)
    public GetAreaDetailTotalResponse getAreaDetailTotal(@Valid @RequestBody GetAreaDetailRequest getAreaDetailRequest, HttpServletRequest request) {
        return reportService.getAreaDetailTotal(getAreaDetailRequest);
    }

    @Operation(summary = "分页获取按国家访问统计对比数据")
    @RequestMapping(path = "/getAreaDetailCountryListByCompare", method = RequestMethod.POST)
    public GetAreaDetailComparePageResponse getCountryDetailListByCompare(@Valid @RequestBody GetAreaDetailComparePageRequest getAreaDetailComparePageRequest, HttpServletRequest request) {
        return reportService.getCountryDetailListByCompare(getAreaDetailComparePageRequest);
    }

    @Operation(summary = "分页获取按省份访问统计对比数据")
    @RequestMapping(path = "/getAreaDetailProvinceListByCompare", method = RequestMethod.POST)
    public GetAreaDetailComparePageResponse getProvinceDetailListByCompare(@Valid @RequestBody GetAreaDetailComparePageRequest getAreaDetailComparePageRequest, HttpServletRequest request) {
        return reportService.getProvinceDetailListByCompare(getAreaDetailComparePageRequest);
    }

    @Operation(summary = "分页获取按省过滤城市统计数据")
    @RequestMapping(path = "/getAreaDetailCityList", method = RequestMethod.POST)
    public GetAreaDetailCityResponse getCityDetailListByProvince(@Valid @RequestBody GetAreaDetailCityRequest getAreaDetailCityRequest, HttpServletRequest request) {
        return reportService.getAreaDetailCityList(getAreaDetailCityRequest);
    }
}
