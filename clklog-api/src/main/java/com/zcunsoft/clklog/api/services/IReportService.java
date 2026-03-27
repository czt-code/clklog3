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

import com.zcunsoft.clklog.api.models.area.GetAreaDetailCityRequest;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailCityResponse;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailComparePageRequest;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailComparePageResponse;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailPageRequest;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailPageResponse;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailRequest;
import com.zcunsoft.clklog.api.models.area.GetAreaDetailTotalResponse;
import com.zcunsoft.clklog.api.models.channel.*;
import com.zcunsoft.clklog.api.models.device.GetDeviceDetailPageRequest;
import com.zcunsoft.clklog.api.models.device.GetDeviceDetailPageResponse;
import com.zcunsoft.clklog.api.models.internalsearchword.GetInternalSearchWordDetailRequest;
import com.zcunsoft.clklog.api.models.internalsearchword.GetInternalSearchWordDetailResponse;
import com.zcunsoft.clklog.api.models.os.GetOsDetailRequest;
import com.zcunsoft.clklog.api.models.os.GetOsDetailResponse;
import com.zcunsoft.clklog.api.models.searchword.GetSearchWordDetailRequest;
import com.zcunsoft.clklog.api.models.searchword.GetSearchWordDetailResponse;
import com.zcunsoft.clklog.api.models.sourcewebsite.*;
import com.zcunsoft.clklog.api.models.summary.*;
import com.zcunsoft.clklog.api.models.trend.GetFlowDetailResponse;
import com.zcunsoft.clklog.api.models.trend.GetFlowPreviousMinTotalRequest;
import com.zcunsoft.clklog.api.models.trend.GetFlowTotalResponse;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendDetailCompareRequest;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendDetailCompareResponse;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendDetailRequest;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendTotalRequest;
import com.zcunsoft.clklog.api.models.uservisit.GetUserPvbydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserLatestTimebydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitRequest;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitTimebydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitUribydateResponse;
import com.zcunsoft.clklog.api.models.uservisit.GetUserVisitbydateResponse;
import com.zcunsoft.clklog.api.models.visitor.*;

import java.sql.Timestamp;

/**
 * 统计服务接口
 */
public interface IReportService {

    /**
     * 获取流量概览.
     *
     * @param getFlowRequest 获取流量概览的请求
     * @return 流量概览
     */
    GetFlowResponse getFlow(GetFlowRequest getFlowRequest);

    /**
     * 获取流量趋势.
     *
     * @param getFlowTrendRequest 获取流量趋势的请求
     * @return 获取流量趋势的响应
     */
    GetFlowTrendResponse getFlowTrend(GetFlowTrendRequest getFlowTrendRequest);

    /**
     * 获取访客概览.
     *
     * @param getVisitorRequest 获取访客概览的请求
     * @return 获取访客概览的响应
     */
    GetVisitorSummaryResponse getVisitor(GetVisitorSummaryRequest getVisitorRequest);

    /**
     * 获取Top10搜索词访问统计数据.
     *
     * @param getSearchWordRequest 获取Top10搜索词的请求
     * @return 获取Top10搜索词的响应
     */
    GetSearchWordResponse getSearchWord(GetSearchWordRequest getSearchWordRequest);

    /**
     * 获取地域访问统计数据.
     *
     * @param getAreaRequest 获取地域访问统计数据的请求
     * @return 获取地域访问统计数据的响应
     */
    GetAreaResponse getArea(GetAreaRequest getAreaRequest);

    /**
     * 分页获取按省访问统计数据.
     *
     * @param getAreaDetailPageRequest 分页获取地域详情的请求
     * @return 分页获取地域详情的响应
     */
    GetAreaDetailPageResponse getAreaDetailList(GetAreaDetailPageRequest getAreaDetailPageRequest);

    /**
     * 分页获取按国家访问统计数据.
     *
     * @param getAreaDetailPageRequest 分页获取地域详情的请求
     * @return 分页获取地域详情的响应
     */
    GetAreaDetailPageResponse getCountryDetailList(GetAreaDetailPageRequest getAreaDetailPageRequest);

    /**
     * 分页获取按国家访问统计对比数据.
     *
     * @param getAreaDetailComparePageRequest 分页获取地域详情对比数据的请求
     * @return 分页获取按国家访问统计对比数据的响应
     */
    GetAreaDetailComparePageResponse getCountryDetailListByCompare(GetAreaDetailComparePageRequest getAreaDetailComparePageRequest);

    /**
     * 分页获取按省份访问统计对比数据.
     *
     * @param getAreaDetailComparePageRequest 分页获取地域详情对比数据的请求
     * @return 分页获取按省份访问统计对比数据的响应
     */
    GetAreaDetailComparePageResponse getProvinceDetailListByCompare(GetAreaDetailComparePageRequest getAreaDetailComparePageRequest);

    /**
     * 分页获取按省过滤城市统计数据.
     *
     * @param getAreaDetailCityRequest 分页获取城市详情的请求
     * @return 分页获取城市详情的响应
     */
    GetAreaDetailCityResponse getAreaDetailCityList(GetAreaDetailCityRequest getAreaDetailCityRequest);

    /**
     * 获取地域访问合计数据.
     *
     * @param getAreaDetailRequest 获取地域详情的请求
     * @return 获取地域访问合计数据的响应
     */
    GetAreaDetailTotalResponse getAreaDetailTotal(GetAreaDetailRequest getAreaDetailRequest);

    /**
     * 获取Top10地域访问统计数据.
     *
     * @param getAreaDetailRequest 获取地域详情的请求
     * @return 获取地域的响应
     */
    GetAreaResponse getAreaDetailTop10(GetAreaDetailRequest getAreaDetailRequest);

    /**
     * 获取搜索词访问统计数据.
     *
     * @param getSearchWordDetailRequest 获取搜索词详情的请求
     * @return 获取站内搜索词分析数据的响应
     */
    GetSearchWordDetailResponse getSearchWordDetail(GetSearchWordDetailRequest getSearchWordDetailRequest);

    /**
     * 获取渠道访问统计数据.
     *
     * @param getChannelDetailRequest 获取渠道详情的请求
     * @return 获取渠道详情的响应
     */
    GetChannelDetailResponse getChannelDetail(GetChannelDetailRequest getChannelDetailRequest);

    /**
     * 获取渠道概览数据.
     *
     * @param getChannelOverviewRequest 获取渠道概览的请求
     * @return 获取渠道概览的响应
     */
    GetChannelOverviewResponse getChannelOverview(GetChannelOverviewRequest getChannelOverviewRequest);

    /**
     * 分页获取来源网站访问统计数据.
     *
     * @param getSourceWebsiteDetailPageRequest 分页获取来源网站详情的请求
     * @return 分页获取来源网站详情的响应
     */
    GetSourceWebsiteDetailPageResponse getSourceWebSiteDetail(GetSourceWebsiteDetailPageRequest getSourceWebsiteDetailPageRequest);

    /**
     * 获取访客统计合计的请求.
     *
     * @param getVisitorDetailRequest 获取访客详情的请求
     * @return 获取访客统计合计的响应
     */
    GetVisitorTotalResponse getVisitorTotal(GetVisitorDetailRequest getVisitorDetailRequest);

    /**
     * 获取新老访客访问统计数据.
     *
     * @param getVisitorDetailRequest 获取访客详情的请求
     * @return 获取新老访客访问统计数据的响应
     */
    GetVisitorDetailResponse getVisitorDetail(GetVisitorDetailRequest getVisitorDetailRequest);

    /**
     * 获取访客按渠道统计数据.
     *
     * @param getVisitorChannelRequest 获取访客渠道详情的请求
     * @return 获取访客按渠道统计数据的响应
     */

    GetVisitorChannelResponse getVisitorChannel(GetVisitorChannelRequest getVisitorChannelRequest);

    /**
     * 分页获取访客列表.
     *
     * @param getVisitorListPageRequest 分页获取访客列表的请求
     * @return 分页获取访客列表的响应
     */
    GetVisitorListPageResponse getVisitorList(GetVisitorListPageRequest getVisitorListPageRequest);

    /**
     * 分页获取访客访问明细.
     *
     * @param getVisitorSessionListPageRequest 分页获取用户访问列表的请求
     * @return 分页获取访客访问明细的响应
     */
    GetVisitorSessionListPageResponse getVisitorSessionList(GetVisitorSessionListPageRequest getVisitorSessionListPageRequest);

    /**
     * 分页获取访客单次访问的页面明细.
     *
     * @param getVisitorSessionUriListPageRequest 分页获取用户访问页面明细的请求
     * @return 分页获取访客单次访问的页面明细的响应
     */
    GetVisitorSessionUriListPageResponse getVisitorSessionUriList(GetVisitorSessionUriListPageRequest getVisitorSessionUriListPageRequest);

    /**
     * 获取访客基本信息.
     *
     * @param getVisitorDetailinfoRequest 获取访客基本信息的请求
     * @return 获取访客基本信息的响应
     */
    GetVisitorDetailinfoResponse getVisitorDetailinfo(GetVisitorDetailinfoRequest getVisitorDetailinfoRequest);

    /**
     * 获取各访问时长区间内的访客数.
     *
     * @param getUserVisitRequest 获取忠诚度的请求
     * @return 获取各访问时长区间内的访客数的响应
     */
    GetUserVisitTimebydateResponse getUserVisitTime(GetUserVisitRequest getUserVisitRequest);

    /**
     * 获取各访问次数区间内的访客数.
     *
     * @param getUserVisitRequest 获取忠诚度的请求
     * @return 获取各访问次数区间内的访客数的响应
     */
    GetUserVisitbydateResponse getUserVisit(GetUserVisitRequest getUserVisitRequest);

    /**
     * 获取各访问页数区间内的访客数.
     *
     * @param getUserVisitRequest 获取忠诚度的请求
     * @return 获取各访问页数区间内的访客数的响应
     */
    GetUserPvbydateResponse getUserPv(GetUserVisitRequest getUserVisitRequest);

    /**
     * 获取上次访问时间区间内的访客数.
     *
     * @param getUserVisitRequest 获取忠诚度的请求
     * @return 获取上次访问时间区间内的访客数的响应
     */
    GetUserLatestTimebydateResponse getUserLatestTime(GetUserVisitRequest getUserVisitRequest);

    /**
     * 获取项目的日志开始日期.
     *
     * @return 项目的日志开始日期
     */
    Timestamp getProjectNameStartStatDate();

    /**
     * 获取Top10来源网站访问统计数据.
     *
     * @param getSourceWebsiteDetailRequest 获取来源网站详情的请求
     * @return 获取Top10来源网站访问统计数据的响应
     */
    GetSourceWebsiteTop10Response getSourceWebSiteTop10(GetSourceWebsiteDetailRequest getSourceWebsiteDetailRequest);

    /**
     * 获取来源网站访问合计数据.
     *
     * @param getSourceWebsiteDetailRequest 获取来源网站详情的请求
     * @return 获取来源网站访问合计数据的响应
     */
    GetSourceWebsiteTotalResponse getSourceWebSiteTotal(GetSourceWebsiteDetailRequest getSourceWebsiteDetailRequest);

    /**
     * 分页获取设备访问统计数据.
     *
     * @param getDeviceDetailPageRequest 分页获取设备详情的请求
     * @return 分页获取设备访问统计数据的响应
     */
    GetDeviceDetailPageResponse getDeviceDetailPageList(GetDeviceDetailPageRequest getDeviceDetailPageRequest);

    /**
     * 获取流量合计数据.
     *
     * @param getFlowTrendTotalRequest 获取流量趋势统计合计的请求
     * @return 获取流量合计的响应
     */
    GetFlowTotalResponse getFlowTotal(GetFlowTrendTotalRequest getFlowTrendTotalRequest);

    /**
     * 获取流量统计数据.
     *
     * @param getFlowTrendDetailRequest 获取流量趋势详情的请求
     * @return 获取流量统计数据的响应
     */
    GetFlowDetailResponse getFlowDetail(GetFlowTrendDetailRequest getFlowTrendDetailRequest);

    /**
     * 获取近n小时的流量统计数据.
     *
     * @param getFlowTrendDetailRequest 获取流量趋势详情的请求
     * @return 获取流量统计数据的响应
     */
    GetFlowDetailResponse getFlowDetailByPreviousHour(GetFlowTrendDetailRequest getFlowTrendDetailRequest);

    /**
     * 获取流量趋势统计对比数据.
     *
     * @param getFlowTrendDetailCompareRequest 获取流量趋势统计对比的请求
     * @return 获取流量趋势统计对比数据的响应
     */
    GetFlowTrendDetailCompareResponse getFlowDetailByCompare(GetFlowTrendDetailCompareRequest getFlowTrendDetailCompareRequest);

    /**
     * 获取访问日志.
     *
     * @param getLogAnalysisListPageRequest 分页获取实时数据的请求
     * @return 获取访问日志的响应
     */
    GetLogAnalysisListPageResponse getLogAnalysisList(GetLogAnalysisListPageRequest getLogAnalysisListPageRequest);

    /**
     * 获取访问日志(按会话ID分组).
     *
     * @param getLogAnalysisSessionListPageRequest 分页获取会话数据的请求
     * @return 分页获取访问日志(按会话ID分组)的响应
     */
    GetLogAnalysisSessionListPageResponse getLogAnalysisListGroupByEventSessionId(GetLogAnalysisSessionListPageRequest getLogAnalysisSessionListPageRequest);

    /**
     * 获取操作系统统计数据
     *
     * @param getOsDetailRequest the get os detail request
     * @return 获取操作系统详情的响应
     */
    GetOsDetailResponse getOsDetail(GetOsDetailRequest getOsDetailRequest);

    /**
     * 获取活跃用户周期趋势数据
     *
     * @param getVisitorBaseTrendRequest 获取用户信息的请求
     * @return 获取活跃用户周期趋势数据的响应
     */
    GetVisitorBaseTrendResponse getVisitorActiveTrend(GetVisitorBaseTrendRequest getVisitorBaseTrendRequest);

    /**
     * 获取回流/沉默用户周期趋势数据
     *
     * @param getVisitorBaseTrendRequest 获取用户信息的请求
     * @return 获取回流/沉默用户周期趋势数据
     */
    GetVisitorBaseTrendResponse getVisitorRevisitAndSilentTrend(GetVisitorBaseTrendRequest getVisitorBaseTrendRequest);


    /**
     * 获取留存用户周期趋势数据.
     *
     * @param getVisitorBaseTrendRequest 获取用户信息的请求
     * @return 获取留存用户周期趋势数据的响应
     */
    GetVisitorBaseRemainTrendResponse getVisitorRemainTrend(GetVisitorBaseTrendRequest getVisitorBaseTrendRequest);

    /**
     * 获取流失用户周期趋势数据.
     *
     * @param getVisitorBaseTrendRequest 获取用户信息的请求
     * @return 获取流失用户周期趋势数据的响应
     */
    GetVisitorBaseChurnTrendResponse getVisitorChurnTrend(GetVisitorBaseTrendRequest getVisitorBaseTrendRequest);

    /**
     * 获取近n分钟流量统计
     *
     * @param getFlowPreviousMinTotalRequest 获取流量近n分钟实时统计请求
     * @return 获取流量趋势统计合计的响应
     */
    GetFlowTotalResponse getFlowPreviousMinTotal(GetFlowPreviousMinTotalRequest getFlowPreviousMinTotalRequest);

    /**
     * 获取访问深度
     *
     * @param getUserVisitRequest 获取忠诚度的请求
     * @return 获取访问深度的响应
     */
    GetUserVisitUribydateResponse getUserVisitUri(GetUserVisitRequest getUserVisitRequest);

    /**
     * 获取Top10搜索词访问统计数据
     *
     * @param getSearchWordRequest 获取Top10搜索词的请求
     * @return 获取Top10搜索词访问统计数据的响应
     */
    GetSearchWordResponse getInternalSearchWordTop10(GetSearchWordRequest getSearchWordRequest);

    /**
     * 获取站内搜索词详情
     *
     * @param getInternalSearchWordDetailRequest 获取站内搜索词详情的请求
     * @return 获取搜索词详情的响应
     */
    GetInternalSearchWordDetailResponse getInternalSearchWordDetail(GetInternalSearchWordDetailRequest getInternalSearchWordDetailRequest);

    /**
     * 加载Url规则.
     */
    void loadUrlRule();

    /**
     * 获取项目渠道列表.
     *
     * @param getChannelRequest 获取项目渠道的请求
     * @return 获取项目渠道的响应
     */
    GetChannelResponse getChannelList(GetChannelRequest getChannelRequest);

    /**
     * 缓存项目渠道列表.
     *
     */
    void loadChannelList();

    /**
     * 缓存项目的日志天数
     */
    void loadProjectStatDateCount();
}
