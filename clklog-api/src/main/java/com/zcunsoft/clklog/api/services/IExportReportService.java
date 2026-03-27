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

import java.sql.Timestamp;
import java.util.List;

import com.zcunsoft.clklog.api.models.channel.GetChannelDetailResponse;
import com.zcunsoft.clklog.api.models.device.GetDeviceDetailResponse;
import com.zcunsoft.clklog.api.models.os.GetOsDetailResponse;
import com.zcunsoft.clklog.api.models.searchword.GetSearchWordDetailResponse;
import com.zcunsoft.clklog.api.models.sourcewebsite.GetSourceWebsiteDetailPageResponse;
import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import com.zcunsoft.clklog.api.models.trend.GetFlowTrendDetailResponse;
import com.zcunsoft.clklog.api.models.uservisit.BaseUserVisit;
import com.zcunsoft.clklog.api.models.visitor.GetVisitorDetailResponse;
import com.zcunsoft.clklog.api.poi.DownloadAreaRequest;
import com.zcunsoft.clklog.api.poi.DownloadBaseRequest;
import com.zcunsoft.clklog.api.poi.DownloadChannelRequest;
import com.zcunsoft.clklog.api.poi.DownloadDeviceRequest;
import com.zcunsoft.clklog.api.poi.DownloadFlowTrendRequest;
import com.zcunsoft.clklog.api.poi.DownloadOsRequest;
import com.zcunsoft.clklog.api.poi.DownloadRequest;
import com.zcunsoft.clklog.api.poi.DownloadSearchWordRequest;
import com.zcunsoft.clklog.api.poi.DownloadSourceWebsiteRequest;
import com.zcunsoft.clklog.api.poi.DownloadVisitorListRequest;
import com.zcunsoft.clklog.api.poi.DownloadVisitorRequest;

/**
 * 下载统计结果服务接口
 */
public interface IExportReportService {

    /**
     * 获取流量趋势分析数据
     *
     * @param downloadFlowTrendRequest 下载流量趋势分析的请求
     * @return 获取流量趋势分析数据的响应
     */
    GetFlowTrendDetailResponse getFlowTrendDetail(DownloadFlowTrendRequest downloadFlowTrendRequest);

    /**
     * 获取站外搜索词分析数据
     *
     * @param downloadSearchWordRequest 下载搜索词的请求
     * @return 获取站外搜索词分析数据的响应
     */
    GetSearchWordDetailResponse getSearchWordDetail(DownloadSearchWordRequest downloadSearchWordRequest);

    /**
     * 获取站内搜索词分析数据
     *
     * @param downloadSearchWordRequest 下载搜索词的请求
     * @return 获取站内搜索词分析数据的响应
     */
    GetSearchWordDetailResponse getInternalSearchWordDetail(DownloadSearchWordRequest downloadSearchWordRequest);

    /**
     * 获取地域分析数据(按省份)
     *
     * @param downloadAreaRequest 下载地域分析的请求
     * @return 地域分析数据(按省份)
     */
    List<FlowDetail> getAreaDetailList(DownloadAreaRequest downloadAreaRequest);

    /**
     * 获取地域分析数据(按国家)
     *
     * @param downloadAreaRequest 下载地域分析的请求
     * @return 地域分析数据(按国家)
     */
    List<FlowDetail> getAreaDetailCountryList(DownloadAreaRequest downloadAreaRequest);

    /**
     * 获取地域分析数据(按城市)
     *
     * @param downloadAreaRequest 下载地域分析的请求
     * @return 地域分析数据(按城市)
     */
    List<FlowDetail> getAreaDetailCityList(DownloadAreaRequest downloadAreaRequest);

    /**
     * 获取地域统计分析数据
     *
     * @param downloadAreaRequest 下载地域分析的请求
     * @return 地域统计分析数据
     */
    FlowDetail getAreaDetailTotal(DownloadAreaRequest downloadAreaRequest);

    /**
     * 获取受访页面统计
     *
     * @param downloadRequest 下载请求
     * @return {@link FlowDetail }
     */
    FlowDetail getVisitUriTotal(DownloadRequest downloadRequest);

    /**
     * 获取受访页面统计列表
     *
     * @param downloadRequest 下载请求
     * @return 受访页面统计列表
     */
    List<FlowDetail> getVisitUriDetailList(DownloadRequest downloadRequest);

    /**
     * 获取来源网站分析数据
     *
     * @param downloadSourceWebsiteRequest 下载来源网站分析的请求
     * @return 获取来源网站分析数据的响应
     */
    GetSourceWebsiteDetailPageResponse getSourceWebSiteDetail(
            DownloadSourceWebsiteRequest downloadSourceWebsiteRequest);

    /**
     * 获取新老访客统计数据
     *
     * @param channel     渠道
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @param projectName 项目编码
     * @param country     国家
     * @param province    省份
     * @param visitorType 访客类型
     * @return 新老访客统计数据
     */
    FlowDetail getVisitorTotal(List<String> channel, Timestamp startTime, Timestamp endTime, String projectName,
                               List<String> country, List<String> province, String visitorType);

    /**
     * 获取新老访客分析数据
     *
     * @param downloadVisitorRequest 下载新老访客分析的请求
     * @return 获取新老访客分析数据的响应
     */
    GetVisitorDetailResponse getVisitorDetail(DownloadVisitorRequest downloadVisitorRequest);

    /**
     * 获取设备分析数据
     *
     * @param downloadDeviceRequest 下载设备分析的请求
     * @return 获取设备分析数据的响应
     */
    GetDeviceDetailResponse getDeviceDetail(DownloadDeviceRequest downloadDeviceRequest);

    /**
     * 获取渠道分析数据
     *
     * @param downloadChannelRequest 下载渠道分析的请求
     * @return 获取渠道分析数据的响应
     */
    GetChannelDetailResponse getChannelDetail(DownloadChannelRequest downloadChannelRequest);

    /**
     * 获取访客列表分析数据
     *
     * @param downloadVisitorListRequest 下载访客列表分析的请求
     * @return 访客列表分析数据
     */
    List<FlowDetail> getVisitorList(DownloadVisitorListRequest downloadVisitorListRequest);

    /**
     * 获取用户忠诚度-访问时长分析数据
     *
     * @param downloadBaseRequest 下载基本请求
     * @return 用户忠诚度-访问时长分析数据
     */
    List<BaseUserVisit> getUserVisitTime(DownloadBaseRequest downloadBaseRequest);

    /**
     * 获取用户忠诚度-访问页数分析数据
     *
     * @param downloadBaseRequest 下载基本请求
     * @return 用户忠诚度-访问页数分析数据
     */
    List<BaseUserVisit> getUserVisit(DownloadBaseRequest downloadBaseRequest);

    /**
     * 获取用户忠诚度-访问次数分析数据
     *
     * @param downloadBaseRequest 下载基本请求
     * @return 用户忠诚度-访问次数分析数据
     */
    List<BaseUserVisit> getUserPv(DownloadBaseRequest downloadBaseRequest);

    /**
     * 获取访问深度分析数据
     *
     * @param downloadBaseRequest 下载基本请求
     * @return 访问深度分析数据
     */
    List<BaseUserVisit> getUserVisitUri(DownloadBaseRequest downloadBaseRequest);

    /**
     * 获取最近访问时间区间内的分析数据
     *
     * @param downloadBaseRequest 下载基本请求
     * @return 最近访问时间区间内的分析数据
     */
    List<BaseUserVisit> getUserLatestTime(DownloadBaseRequest downloadBaseRequest);

    /**
     * 获取操作系统分析数据
     *
     * @param downloadOsRequest 下载操作系统分析的请求
     * @return 获取操作系统分析数据的响应
     */
    GetOsDetailResponse getOsDetail(DownloadOsRequest downloadOsRequest);
}
