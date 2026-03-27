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
export function getSourceWebSiteTotalApi(params) {
  return request({
    url: '/sourcewebsite/getSourceWebSiteTotal',
    method: 'post',
    data: params
  })
}
// 获取Top10来源网站10 
export function getSourceWebsiteApi(params) {
  return request({
    url: '/sourcewebsite/getSourceWebSiteTop10',
    method: 'post',
    data: params
  })
}

// 分页获取来源网站详情 详情 
export function getSourceSiteDetailApi(params) {
  return request({
    url: '/sourcewebsite/getSourceWebSiteDetail',
    method: 'post',
    data: params
  })
}

// 获取Top10来源网站详情
export function getSourceWebSiteDetailTop10Api(params) {
  return request({
    url: '/sourcewebsite/getSourceWebSiteDetailTop10',
    method: 'post',
    data: params
  })
}
