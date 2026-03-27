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

export function getFlowApi(params) {
  return request({
    url: '/flow/getFlow',
    method: 'post',
    data: params
  })
}
// 头部
export function getFlowTotalApi(params) {
  return request({
    url: '/flow/getFlowTotal',
    method: 'post',
    data: params
  })
}
// echarts
export function getFlowTrendApi(params) {
  return request({
    url: '/flow/getFlowTrend',
    method: 'post',
    data: params
  })
}
// table detail
export function getFlowDetailApi(params) {
  return request({
    url: '/flow/getFlowDetail',
    method: 'post',
    data: params
  })
}
// 弃用 进行拆分接口
export function getFlowTrendDetailApi(params) {
  return request({
    url: '/flow/getFlowTrendDetail',
    method: 'post',
    data: params
  })
}
// // 获取流量总数
// export function getFlowDetailApi(params) {
//   return request({
//     url: '/flow/getFlowDetail',
//     method: 'post',
//     data: params
//   })
// }
// 获取n分钟合计数据
export function getFlowPreviousMinTotalApi(params) {
  return request({
    url: '/flow/getFlowPreviousMinTotal',
    method: 'post',
    data: params
  })
}
