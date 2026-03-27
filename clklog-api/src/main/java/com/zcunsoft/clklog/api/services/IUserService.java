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

package com.zcunsoft.clklog.api.services;


import com.zcunsoft.clklog.api.models.channel.GetChannelOverviewRequest;
import com.zcunsoft.clklog.api.models.channel.GetChannelOverviewResponse;
import com.zcunsoft.clklog.api.models.summary.GetUserSummaryRequest;
import com.zcunsoft.clklog.api.models.summary.GetUserSummaryResponse;
import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import com.zcunsoft.clklog.api.models.trend.GetFlowTotalResponse;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendTotalRequest;
import com.zcunsoft.clklog.api.models.user.*;
import com.zcunsoft.clklog.api.models.uservisit.GetUserLatestTimebydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitRequest;
import com.zcunsoft.clklog.api.models.visitor.GetLogAnalysisSessionListPageRequest;
import com.zcunsoft.clklog.api.models.visitor.GetLogAnalysisSessionListPageResponse;
import com.zcunsoft.clklog.api.poi.DownloadUserListRequest;

import javax.validation.Valid;
import java.util.List;

/**
 * 统计服务接口
 */
public interface IUserService {


    /**
     * 分页获取用户列表.
     *
     * @param getUserListPageRequest 分页获取用户列表的请求
     * @return 分页获取用户列表的响应
     */
    GetUserListPageResponse getUserList(GetUserListPageRequest getUserListPageRequest);

    /**
     * 分页获取用户访问明细.
     *
     * @param getUserSessionListPageRequest 分页获取用户访问列表的请求
     * @return 分页获取用户访问明细的响应
     */
    GetUserSessionListPageResponse getUserSessionList(GetUserSessionListPageRequest getUserSessionListPageRequest);

    /**
     * 分页获取用户单次访问的页面明细.
     *
     * @param getUserSessionUriListPageRequest 分页获取用户访问页面明细的请求
     * @return 分页获取用户单次访问的页面明细的响应
     */
    GetUserSessionUriListPageResponse getUserSessionUriList(GetUserSessionUriListPageRequest getUserSessionUriListPageRequest);

    /**
     * 获取用户基本信息.
     *
     * @param getUserDetailInfoRequest 获取用户基本信息的请求
     * @return 获取用户基本信息的响应
     */
    GetUserDetailInfoResponse getUserDetailInfo(GetUserDetailInfoRequest getUserDetailInfoRequest);


    /**
     * 获取用户列表分析数据
     *
     * @param downloadUserListRequest 下载用户列表分析的请求
     * @return 用户列表分析数据
     */
    List<FlowDetail> getAllUserList(DownloadUserListRequest downloadUserListRequest);

    /**
     * 获取用户属性
     *
     * @param getUserPropRequest 获取用户属性的请求
     * @return 获取用户属性的响应
     */
    GetUserPropResponse getUserProp(GetUserPropRequest getUserPropRequest);

    /**
     * 获取用户概览.
     *
     * @param getUserRequest 获取用户概览的请求
     * @return 获取用户概览的响应
     */
    GetUserSummaryResponse getUser(GetUserSummaryRequest getUserRequest);

    /**
     * 获取用户统计合计的请求.
     *
     * @param getUserDetailRequest 获取用户详情的请求
     * @return 获取用户统计合计的响应
     */
    GetUserTotalResponse getUserTotal(GetUserDetailRequest getUserDetailRequest);

    /**
     * 获取新老用户访问统计数据.
     *
     * @param getUserDetailRequest 获取用户详情的请求
     * @return 获取新老用户访问统计数据的响应
     */
    GetUserDetailResponse getUserDetail(GetUserDetailRequest getUserDetailRequest);

    /**
     * 获取用户按渠道统计数据.
     *
     * @param getUserChannelRequest 获取用户渠道详情的请求
     * @return 获取用户按渠道统计数据的响应
     */
    GetUserChannelResponse getUserChannel(@Valid GetUserChannelRequest getUserChannelRequest);


    /**
     * 获取活跃用户周期趋势数据
     *
     * @param getUserBaseTrendRequest 获取用户信息的请求
     * @return 获取活跃用户周期趋势数据的响应
     */
    GetUserBaseTrendResponse getUserActiveTrend(GetUserBaseTrendRequest getUserBaseTrendRequest);

    /**
     * 获取回流/沉默用户周期趋势数据
     *
     * @param getUserBaseTrendRequest 获取用户信息的请求
     * @return 获取回流/沉默用户周期趋势数据
     */
    GetUserBaseTrendResponse getUserRevisitAndSilentTrend(GetUserBaseTrendRequest getUserBaseTrendRequest);


    /**
     * 获取留存用户周期趋势数据.
     *
     * @param getUserBaseTrendRequest 获取用户信息的请求
     * @return 获取留存用户周期趋势数据的响应
     */
    GetUserBaseRemainTrendResponse getUserRemainTrend(GetUserBaseTrendRequest getUserBaseTrendRequest);

    /**
     * 获取流失用户周期趋势数据.
     *
     * @param getUserBaseTrendRequest 获取用户信息的请求
     * @return 获取流失用户周期趋势数据的响应
     */
    GetUserBaseChurnTrendResponse getUserChurnTrend(GetUserBaseTrendRequest getUserBaseTrendRequest);

    GetUserLatestTimebydateResponse getUserLatestTime(GetUserVisitRequest getUserVisitRequest);

    GetLogAnalysisSessionListPageResponse getLogAnalysisListGroupByEventSessionId(
            GetLogAnalysisSessionListPageRequest getLogAnalysisSessionListPageRequest);

    GetChannelOverviewResponse getChannelOverview(GetChannelOverviewRequest getChannelOverviewRequest);

    GetFlowTotalResponse getFlowTotal(GetFlowTrendTotalRequest getFlowTrendTotalRequest);
}
