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

// 获取Top10受访页面
export function getVisitUriApi(params) {
  return request({
    url: '/visituri/getVisitUri',
    method: 'post',
    data: params
  })
}

// 获取地域详情
export function getVisitUriTotalApi(params) {
  return request({
    url: '/visituri/getVisitUriTotal',
    method: 'post',
    data: params
  })
}
// 树状结构
export function getVisitUriPathTreeTotalApi(params) {
  return request({
    url: '/visituri/getVisitUriPathTreeTotal',
    method: 'post',
    data: params
  })
}

// 获取单个受访页面访问统计数据
export function getVisitOneUriTotalApi(params) {
  return request({
    url: '/visituri/getVisitUriDetailTotal',
    method: 'post',
    data: params
  })
}
// 获取单个受访页面访问趋势数据
export function getVisitOneUriTrendApi(params) {
  return request({
    url: '/visituri/getVisitUriDetailTrend',
    method: 'post',
    data: params
  })
}

// 获取单个受访页面访问趋势数据
export function getVisitUriDetailApi(params) {
  return request({
    url: '/visituri/getVisitUriDetailList',
    method: 'post',
    data: params
  })
}
