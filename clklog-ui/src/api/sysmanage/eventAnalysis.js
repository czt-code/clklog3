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
// tracking api 
// 分页获取事件分析数据
export function getEventListApi(params) {
  return request({
    url: '/event/getEventList',
    method: 'post',
    data: params
  })
}
// 分页获取日志事件明细数据
export function getLogEventlListApi(params) {
  return request({
    // url: '/event/getLogEventlList',
    url: '/event/getLogEventList',
    method: 'post',
    data: params
  })
}
// 分页获取事件详情分析数据
export function getEventDetailListApi(params) {
  return request({
    url: '/event/getEventDetailList',
    method: 'post',
    data: params
  })
}

// 获取事件属性清单
export function getEventPropertyListApi(params) {
  return request({
    url: '/event/getEventPropertyList',
    method: 'post',
    data: params
  })
}

// 分页获取事件详情分析数据
export function getEventDetailTrendApi(params) {
  return request({
    url: '/event/getEventDetailTrend',
    method: 'post',
    data: params
  })
}
