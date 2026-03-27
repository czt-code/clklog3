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

import java.util.List;

import com.zcunsoft.clklog.api.models.event.EventPropertySim;
import com.zcunsoft.clklog.api.models.event.GetEventDetailPageRequest;
import com.zcunsoft.clklog.api.models.event.GetEventDetailPageResponseData;
import com.zcunsoft.clklog.api.models.event.GetEventDetailTrendRequest;
import com.zcunsoft.clklog.api.models.event.GetEventDetailTrendResponse;
import com.zcunsoft.clklog.api.models.event.GetEventListPageRequest;
import com.zcunsoft.clklog.api.models.event.GetEventListPageResponse;
import com.zcunsoft.clklog.api.models.event.GetLogEventPageRequest;
import com.zcunsoft.clklog.api.models.event.GetLogEventPageResponse;
import com.zcunsoft.clklog.api.poi.DownloadLogEventDetailRequest;

/**
 * 事件服务接口
 */
public interface IEventService {

    /**
     * 获取事件列表
     *
     * @param getEventListPageRequest 获取事件列表的请求
     * @return 获取事件列表的响应
     */
    GetEventListPageResponse getEventList(GetEventListPageRequest getEventListPageRequest);

    /**
     * 获取事件详情趋势
     *
     * @param getEventDetailTrendRequest 获取事件趋势的请求
     * @return 获取事件趋势的请求的响应
     */
    GetEventDetailTrendResponse getEventDetailTrend(GetEventDetailTrendRequest getEventDetailTrendRequest);

    /**
     * 获取事件详情列表
     *
     * @param getEventDetailPageRequest 获取事件详情的请求
     * @return 事件详情列表
     */
    GetEventDetailPageResponseData getEventDetailList(GetEventDetailPageRequest getEventDetailPageRequest);

    /**
     * 获取事件详情列表不分页(导出用)
     *
     * @param downloadLogEventDetailRequest 下载事件详情的请求
     * @return 事件详情列表
     */
    GetEventDetailPageResponseData getEventDetailListExport(
            DownloadLogEventDetailRequest downloadLogEventDetailRequest);

    /**
     * 分页获取日志明细
     *
     * @param getLogEventPageRequest 获取事件详情的请求
     * @return 日志明细列表
     */
    GetLogEventPageResponse getLogEventList(GetLogEventPageRequest getLogEventPageRequest);

    /**
     * 获取项目的事件属性清单
     *
     * @param projectName 项目编码
     * @param eventName   事件
     * @return 事件属性清单
     */
    List<EventPropertySim> getEventPropertyList(String projectName, String eventName);

    /**
     * 获取项目的用户属性清单
     *
     * @param projectName 项目编码
     * @return 用户属性清单
     */
    List<EventPropertySim> getUserPropertyList(String projectName);

}
