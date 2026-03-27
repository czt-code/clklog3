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

import com.zcunsoft.clklog.api.models.trend.FlowDetail;
import com.zcunsoft.clklog.api.models.user.GetUserDetailResponse;
import com.zcunsoft.clklog.api.models.uservisit.BaseUserVisit;
import com.zcunsoft.clklog.api.poi.DownloadBaseRequest;
import com.zcunsoft.clklog.api.poi.DownloadUserRequest;

import java.sql.Timestamp;
import java.util.List;

/**
 * 下载用户相关的统计结果服务接口
 */
public interface IExportUserService {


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
    FlowDetail getUserTotal(List<String> channel, Timestamp startTime, Timestamp endTime, String projectName,
                            List<String> country, List<String> province, String visitorType);

    /**
     * 获取新老访客分析数据
     *
     * @param downloadUserRequest 下载新老访客分析的请求
     * @return 获取新老访客分析数据的响应
     */
    GetUserDetailResponse getUserDetail(DownloadUserRequest downloadUserRequest);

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


}
