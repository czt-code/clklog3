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

import request from '@/utils/request'

//获取访客
export function getVisitorApi(params) {
  return request({
    url: '/user/getUser',
    method: 'post',
    data: params
  })
}
//获取访客统计
export function getVisitorTotalApi(params) {
  return request({
    url: '/user/getUserTotal',
    method: 'post',
    data: params
  })
}
// 获取访客详情列表
export function getVisitorListApi(params) {
  return request({
    url: '/user/getUserList',
    method: 'post',
    data: params
  })
}

// 获取访客详情
export function getVisitorDetailApi(params) {
  return request({
    url: '/user/getUserDetail',
    method: 'post',
    data: params
  })
}

// 获取访客渠道分析
export function getVisitorChannelApi(params) {
  return request({
    url: '/user/getUserChannel',
    method: 'post',
    data: params
  })
}

// 左边用户基本信息
 export function getVisitorDetailinfoApi(params) {
  return request({
    url: '/user/getUserDetailInfo',
    method: 'post',
    data: params
  })
}
// 右边访问明细 ，按时间降序显示每次访问数据，接口为分页接口
 export function getVisitorSessionListApi(params) {
  return request({
    url: '/user/getUserSessionList',
    method: 'post',
    data: params
  })
}
// 3、每次访问明细数据，接口为分页接口
 export function getVisitorSessionUriListApi(params) {
  return request({
    url: '/user/getUserSessionUriList',
    method: 'post',
    data: params
  })
}

// 获取活跃用户周期趋势数据
export function getVisitorActiveTrendApi(params) {
  return request({
    url: '/user/getUserActiveTrend',
    method: 'post',
    data: params
  })
}
// 获取流失留存用户数据
export function getVisitorChunrAndRemainTrendApi(params) {
  return request({
    url: '/user/getUserChunrAndRemainTrend',
    method: 'post',
    data: params
  })
}
// 留存
export function getVisitorRemainTrendApi(params) {
  return request({
    url: '/user/getUserRemainTrend',
    method: 'post',
    data: params
  })
}
// 流失
export function getVisitorChurnTrendApi(params) {
  return request({
    url: '/user/getUserChurnTrend',
    method: 'post',
    data: params
  })
}


export function getVisitorRevisitAndSilentTrendApi(params) {
  return request({
    url: '/user/getUserRevisitAndSilentTrend',
    method: 'post',
    data: params
  })
}

export function getLogAnalysisListApi(params) {
  return request({
    url: '/user/getLogAnalysisListGroupByEventSessionId',
    method: 'post',
    data: params
  })
}

export function getLogByEventSessionIdApi(params) {
  return request({
    url: '/user/getLogAnalysisListGroupByEventSessionId',
    method: 'post',
    data: params
  })
}
