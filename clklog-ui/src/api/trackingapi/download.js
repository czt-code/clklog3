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

import request from "@/utils/requestDownLoad";
// 趋势分析
export function exportFlowTrendDetailApi(params) {
  return request({
    url: "/download/exportFlowTrendDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 站外搜索
export function exportSearchWordDetailApi(params) {
  return request({
    url: "/download/exportSearchWordDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 站内搜索
export function exportInternalSearchWordDetailApi(params) {
  return request({
    url: "/download/exportInternalSearchWordDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 地域分析
export function exportAreaDetailApi(params) {
  return request({
    url: "/download/exportAreaDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 受访页面分析
export function exportVisitUriDetailApi(params) {
  return request({
    url: "/download/exportVisitUriDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
//  来源网站
export function exportSourceWebsiteDetailApi(params) {
  return request({
    url: "/download/exportSourceWebsiteDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 新老访客
export function exportVisitorDetailApi(params) {
  return request({
    url: "/user/exportUserDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 用户忠诚度分析
export function exportVisitorApi(params) {
  return request({
    url: "/user/exportUser",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 设备分析
export function exportDeviceDetailApi(params) {
  return request({
    url: "/download/exportDeviceDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 操作系统分析
export function exportOsDetailApi(params) {
  return request({
    url: "/download/exportOsDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}


// 渠道分析
export function exportChannelDetailApi(params) {
  return request({
    url: "/download/exportChannelDetail",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 下载用户行为分析 
export function exportUserList(params) {
  return request({
    url: "/user/exportUserList",
    method: "post",
    data: params,
    responseType: "blob",
  });
}

//**** 导出用户标签历史详情数据 ****
export function userHistoryData(params) {
  return request({
    url: "/tag/export/userHistoryData",
    method: "post",
    data: params,
    responseType: "blob",
  });
}

// 导出标签下的用户分布数据
export function userDistributeData(params) {
  return request({
    url: "/tag/export/userDistributeData",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 导出分群下的用户分布数据
export function groupUserDistributeData(params) {
  return request({
    url: "/group/export/userDistributeData",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 导出分群标签历史详情数据
export function groupUserHistoryData(params) {
  return request({
    url: "/group/export/userHistoryData",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
// 下载导出任务结果
export function exportJobDownload(params) {
  return request({
    url: "/exportJob/download",
    method: "post",
    data: params,
    responseType: "blob",
  });
}
