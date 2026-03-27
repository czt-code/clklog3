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

export function totalSummaryApi(params) {
  return request({
    url: '/appCrashed/totalSummary',
    method: 'post',
    data: params
  })
}
// 分页获取崩溃数据
export function getPageApi(params) {
  return request({
    url: '/appCrashed/getPage',
    method: 'post',
    data: params
  })
}
// 获取崩溃分组数据
export function groupedSummaryApi(params) {
    return request({
      url: '/appCrashed/groupedSummary',
      method: 'post',
      data: params
    })
  }
// 获取崩溃分组数据
export function trendSummaryApi(params) {
    return request({
      url: '/appCrashed/trendSummary',
      method: 'post',
      data: params
    })
  }
// 获取崩溃分组数据
export function getPagedSummaryApi(params) {
    return request({
      url: '/appCrashed/getPagedSummary',
      method: 'post',
      data: params
    })
  }