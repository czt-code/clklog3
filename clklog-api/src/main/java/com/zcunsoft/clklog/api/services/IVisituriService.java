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

import com.zcunsoft.clklog.api.models.summary.GetVisitUriRequest;
import com.zcunsoft.clklog.api.models.summary.GetVisitUriResponse;
import com.zcunsoft.clklog.api.models.visituri.*;

public interface IVisituriService {

    /**
     * 获取Top10受访页面访问统计数据.
     *
     * @param getVisitUriRequest 获取Top10受访页面的请求
     * @return 获取Top10受访页面的响应
     */
    GetVisitUriResponse getVisitUri(GetVisitUriRequest getVisitUriRequest);

    /**
     * 获取受访页面访问合计数据.
     *
     * @param getVisitUriDetailRequest 获取受访页面详情的请求
     * @return 获取受访页面访问合计数据的响应
     */
    GetVisitUriTotalResponse getVisitUriTotal(GetVisitUriDetailRequest getVisitUriDetailRequest);

    /**
     * 分页获取受访页面访问统计数据.
     *
     * @param getVisitUriDetailPageRequest 分页获取来源网站详情的请求
     * @return 分页获取来源网站详情的响应
     */
    GetVisitUriDetailPageResponse getVisitUriDetailList(GetVisitUriDetailPageRequest getVisitUriDetailPageRequest);

    /**
     * 获取受访页面访问树形统计数据.
     *
     * @param getVisitUriDetailRequest 获取受访页面详情的请求
     * @return 获取受访页面访问树形统计数据的响应
     */
    GetVisitUriPathTreeTotalResponse getVisitUriPathTreeTotal(GetVisitUriDetailRequest getVisitUriDetailRequest);

    /**
     * 获取资源路径的Top10页面统计数据.
     *
     * @param getVisitUriListOfUriPathRequest 获取指定页面路径的受访页面详情的请求
     * @return 获取资源路径的Top10页面统计数据的响应
     */
    GetVisitUriListOfUriPathResponse getVisitUriListOfUriPath(GetVisitUriListOfUriPathRequest getVisitUriListOfUriPathRequest);

    /**
     * 获取单个受访页面访问统计数据
     *
     * @param getVisitUriTrendRequest 获取单个受访页面趋势详情的请求
     * @return 获取单个受访页面访问统计数据的响应
     */
    GetVisitUriTotalResponse getVisitUriDetailTotal(GetVisitUriDetailTotalRequest getVisitUriTrendRequest);

    /**
     * 获取单个受访页面访问趋势数据
     *
     * @param getVisitUriTrendDetailRequest 获取单个受访页面趋势详情的请求
     * @return 获取单个受访页面访问趋势数据的响应
     */
    GetVisitUriDetailTrendResponse getVisitUriDetailTrend(GetVisitUriDetailTrendRequest getVisitUriTrendDetailRequest);


}
