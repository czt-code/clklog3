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

import com.zcunsoft.clklog.api.models.summary.GetUserSummaryRequest;
import com.zcunsoft.clklog.api.models.summary.GetUserSummaryResponse;
import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import com.zcunsoft.clklog.api.models.user.*;
import com.zcunsoft.clklog.api.models.uservisit.BaseUserVisit;
import com.zcunsoft.clklog.api.models.uservisit.GetUserLatestTimebydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitRequest;
import com.zcunsoft.clklog.api.models.visitor.GetLogAnalysisSessionListPageRequest;
import com.zcunsoft.clklog.api.models.visitor.GetLogAnalysisSessionListPageResponse;
import com.zcunsoft.clklog.api.poi.DownloadBaseRequest;
import com.zcunsoft.clklog.api.poi.DownloadUserListRequest;
import com.zcunsoft.clklog.api.poi.DownloadUserRequest;
import com.zcunsoft.clklog.api.poi.ExcelExportUtils;
import com.zcunsoft.clklog.api.services.IExportUserService;
import com.zcunsoft.clklog.api.services.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 用户分析
 */
@RestController
@RequestMapping(path = "user")
@Tag(name = "用户分析", description = "用户分析")
public class UserController {
    @Resource
    IUserService userService;

    @Resource
    IExportUserService exportUserService;

    @Operation(summary = "获取新老用户访问统计数据")
    @RequestMapping(path = "/getUser", method = RequestMethod.POST)
    public GetUserSummaryResponse getUser(@Valid @RequestBody GetUserSummaryRequest getUserRequest, HttpServletRequest request) {
        return userService.getUser(getUserRequest);
    }

    @Operation(summary = "获取新老用户访问统计数据")
    @RequestMapping(path = "/getUserDetail", method = RequestMethod.POST)
    public GetUserDetailResponse getUserDetail(@Valid @RequestBody GetUserDetailRequest getUserDetailRequest, HttpServletRequest request) {
        return userService.getUserDetail(getUserDetailRequest);
    }

    @Operation(summary = "获取用户类型合计数据")
    @RequestMapping(path = "/getUserTotal", method = RequestMethod.POST)
    public GetUserTotalResponse getUserTotal(@Valid @RequestBody GetUserDetailRequest getUserDetailRequest, HttpServletRequest request) {
        return userService.getUserTotal(getUserDetailRequest);
    }


    @Operation(summary = "获取用户按渠道统计数据")
    @RequestMapping(path = "/getUserChannel", method = RequestMethod.POST)
    public GetUserChannelResponse getUserChannel(@Valid @RequestBody GetUserChannelRequest getUserChannelRequest, HttpServletRequest request) {
        return userService.getUserChannel(getUserChannelRequest);
    }

    @Operation(summary = "分页获取用户列表")
    @RequestMapping(path = "/getUserList", method = RequestMethod.POST)
    public GetUserListPageResponse getUserList(@Valid @RequestBody GetUserListPageRequest getUserListPageRequest, HttpServletRequest request) {
        return userService.getUserList(getUserListPageRequest);
    }

    @Operation(summary = "分页获取用户访问明细")
    @RequestMapping(path = "/getUserSessionList", method = RequestMethod.POST)
    public GetUserSessionListPageResponse getUserSessionList(@Valid @RequestBody GetUserSessionListPageRequest getUserSessionListPageRequest, HttpServletRequest request) {
        return userService.getUserSessionList(getUserSessionListPageRequest);
    }

    @Operation(summary = "分页获取用户单次访问的页面明细")
    @RequestMapping(path = "/getUserSessionUriList", method = RequestMethod.POST)
    public GetUserSessionUriListPageResponse getUserSessionUriList(@Valid @RequestBody GetUserSessionUriListPageRequest getUserSessionUriListPageRequest, HttpServletRequest request) {
        return userService.getUserSessionUriList(getUserSessionUriListPageRequest);
    }

    @Operation(summary = "获取用户基本信息")
    @RequestMapping(path = "/getUserDetailInfo", method = RequestMethod.POST)
    public GetUserDetailInfoResponse getUserDetailInfo(@Valid @RequestBody GetUserDetailInfoRequest getUserDetailInfoRequest, HttpServletRequest request) {
        return userService.getUserDetailInfo(getUserDetailInfoRequest);
    }


    @Operation(summary = "获取活跃用户周期趋势数据")
    @RequestMapping(path = "/getUserActiveTrend", method = RequestMethod.POST)
    public GetUserBaseTrendResponse getUserActiveTrend(@Valid @RequestBody GetUserBaseTrendRequest getUserBaseTrendRequest, HttpServletRequest request) {
        return userService.getUserActiveTrend(getUserBaseTrendRequest);
    }

    @Operation(summary = "获取回流/沉默用户周期趋势数据")
    @RequestMapping(path = "/getUserRevisitAndSilentTrend", method = RequestMethod.POST)
    public GetUserBaseTrendResponse getUserRevisitAndSilentTrend(@Valid @RequestBody GetUserBaseTrendRequest getUserBaseTrendRequest, HttpServletRequest request) {
        return userService.getUserRevisitAndSilentTrend(getUserBaseTrendRequest);
    }

    @Operation(summary = "获取留存用户周期趋势数据")
    @RequestMapping(path = "/getUserRemainTrend", method = RequestMethod.POST)
    public GetUserBaseRemainTrendResponse getUserRemainTrend(@Valid @RequestBody GetUserBaseTrendRequest getUserBaseTrendRequest, HttpServletRequest request) {
        return userService.getUserRemainTrend(getUserBaseTrendRequest);
    }

    @Operation(summary = "获取流失用户周期趋势数据")
    @RequestMapping(path = "/getUserChurnTrend", method = RequestMethod.POST)
    public GetUserBaseChurnTrendResponse getUserChurnTrend(@Valid @RequestBody GetUserBaseTrendRequest getUserBaseTrendRequest, HttpServletRequest request) {
        return userService.getUserChurnTrend(getUserBaseTrendRequest);
    }

    @Operation(summary = "下载用户行为分析")
    @RequestMapping(path = "/exportUserList", method = RequestMethod.POST)
    public void exportUserList(@Valid @RequestBody DownloadUserListRequest downloadUserListRequest, HttpServletRequest request, HttpServletResponse respones) {
        List<FlowDetail> detailList = userService.getAllUserList(downloadUserListRequest);
        try {
            ExcelExportUtils.exportUserList(detailList, downloadUserListRequest.getCols(), request, respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "下载新老访客分析")
    @RequestMapping(path = "/exportUserDetail", method = RequestMethod.POST)
    public void exportUserDetail(@Valid @RequestBody DownloadUserRequest downloadUserRequest, HttpServletRequest request, HttpServletResponse respones) {
        GetUserDetailResponse getUserDetailResponse = exportUserService.getUserDetail(downloadUserRequest);
        FlowDetail totalData = exportUserService.getUserTotal(downloadUserRequest.getChannel(), downloadUserRequest.getStartTime(), downloadUserRequest.getEndTime(), downloadUserRequest.getProjectName(), downloadUserRequest.getCountry(), downloadUserRequest.getProvince(), downloadUserRequest.getVisitorType());
        try {
            ExcelExportUtils.exportVisitorDetail(getUserDetailResponse.getData(), totalData, downloadUserRequest.getCols(), request, respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Operation(summary = "下载用户忠诚度分析")
    @RequestMapping(path = "/exportUser", method = RequestMethod.POST)
    public void exportUser(@Valid @RequestBody DownloadBaseRequest downloadBaseRequest, HttpServletRequest request, HttpServletResponse respones) {
        List<BaseUserVisit> latestTimeList = exportUserService.getUserLatestTime(downloadBaseRequest);
        List<BaseUserVisit> pvList = exportUserService.getUserPv(downloadBaseRequest);
        List<BaseUserVisit> visitList = exportUserService.getUserVisit(downloadBaseRequest);
        List<BaseUserVisit> visitTimeList = exportUserService.getUserVisitTime(downloadBaseRequest);
        List<BaseUserVisit> visitUriList = exportUserService.getUserVisitUri(downloadBaseRequest);
        try {
            ExcelExportUtils.exportVisitorList(pvList, visitList, visitTimeList, visitUriList, latestTimeList, request, respones);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Operation(summary = "获取用户属性")
    @RequestMapping(path = "/getUserProp", method = RequestMethod.POST)
    public GetUserPropResponse getUserProp(@Valid @RequestBody GetUserPropRequest getUserPropRequest, HttpServletRequest request) {
        return userService.getUserProp(getUserPropRequest);
    }

    @Operation(summary = "获取上次访问时间区间内的访客数")
    @RequestMapping(path = "/getUserLatestTime", method = RequestMethod.POST)
    public GetUserLatestTimebydateResponse getUserLatestTime(@Valid @RequestBody GetUserVisitRequest getUserVisitRequest, HttpServletRequest request) {
        return userService.getUserLatestTime(getUserVisitRequest);
    }

    @Operation(summary = "获取访问日志(按会话ID分组)")
    @RequestMapping(path = "/getLogAnalysisListGroupByEventSessionId", method = RequestMethod.POST)
    public GetLogAnalysisSessionListPageResponse getLogAnalysisListGroupByEventSessionId(@Valid @RequestBody GetLogAnalysisSessionListPageRequest getLogAnalysisSessionListPageRequest, HttpServletRequest request) {
        return userService.getLogAnalysisListGroupByEventSessionId(getLogAnalysisSessionListPageRequest);
    }

}
