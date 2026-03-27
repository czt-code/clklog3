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

// 获取地域
export function getAreaApi(params) {
  return request({
    url: '/area/getArea',
    method: 'post',
    data: params
  })
}
//分页获取按国家访问统计数据 
export function getAreaCountryListApi(params) {
  return request({
    url: '/area/getAreaDetailCountryList',
    method: 'post',
    data: params
  })
}
//分页获取按省份访问统计数据 
export function getAreaProvinceListApi(params) {
  return request({
    url: '/area/getAreaDetailList',
    method: 'post',
    data: params
  })
}
//分页获取按国家访问统计对比数据 
export function getAreaCountryCompareApi(params) {
  return request({
    url: '/area/getAreaDetailCountryListByCompare',
    method: 'post',
    data: params
  })
}
//分页获取按国家访问统计对比数据 
export function getAreaProvinceCompareApi(params) {
  return request({
    url: '/area/getAreaDetailProvinceListByCompare',
    method: 'post',
    data: params
  })
}

// 获取地域详情
export function getAreaDetailTotalApi(params) {
  return request({
    url: '/area/getAreaDetailTotal',
    method: 'post',
    data: params
  })
}
// 获取地域列表

export function getAreaDetailListApi(params) {
  return request({
    url: '/area/getAreaDetailList',
    method: 'post',
    data: params
  })
}
// 获取地域TOP10
export function getAreaDetailTop10Api(params) {
  return request({
    url: '/area/getAreaDetailTop10',
    method: 'post',
    data: params
  })
}
// 分页获取按省过滤城市统计数据
export function getAreaDetailCityListApi(params) {
  return request({
    url: '/area/getAreaDetailCityList',
    method: 'post',
    data: params
  })
}