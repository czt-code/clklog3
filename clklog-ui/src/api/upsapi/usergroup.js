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

import request from "@/utils/requestUps";
// 编辑状态
export function status(params) {
  return request({
    url: "/group/status",
    method: "post",
    data: params,
  });
}
// 分群列表
export function getlistpage(params) {
  return request({
    url: "/group/getPageList",
    method: "post",
    data: params,
  });
}
// 分群列表
export function get(params) {
  return request({
    url: "/group/get",
    method: "post",
    data: params,
  });
}
export function edit(params) {
  return request({
    url: "/group/edit",
    method: "post",
    data: params,
  });
}
export function deleteApi(params) {
  return request({
    url: "/group/delete",
    method: "post",
    data: params,
  });
}
export function add(params) {
  return request({
    url: "/group/add",
    method: "post",
    data: params,
  });
}

// 获取分群历史按天统计
export function getHistoryDataByDay(params) {
  return request({
    // url: "/group/history/groupByDay",
    url: "/group/getHistoryDataByDay",
    method: "post",
    data: params,
  });
}
// 获取分群历史按天统计
export function check(params) {
  return request({
    url: "/group/check",
    method: "post",
    data: params,
  });
}
// 预估结果
export function groupEstimate(params) {
  return request({
    url: "/group/estimate",
    method: "post",
    data: params,
  });
}
export function groupTagNow(params) {
  return request({
    url: "/group/tagNow",
    method: "post",
    data: params,
  });
}
// 获取分群历史详情分页
export function getHistoryDataPageList(params) {
  return request({
    url: "/group/getHistoryDataPageList",
    method: "post",
    data: params,
  });
}
// // 获取用户的全部标签和标签值
// export function distributeCount(params) {
//   return request({
//     url: "/group/userNumber/distribute/count",
//     method: "post",
//     data: params,
//   });
// }

// 分页获取用户分群下的用户信息
export function getGroupUserPageList(params) {
  return request({
    url: "/group/getUserPageList",
    method: "post",
    data: params,
  });
}
// 获取分群下的用户分布统计数据
export function getUserDistributeStats(params) {
  return request({
    url: "/group/getUserDistributeStats",
    method: "post",
    data: params,
  });
}
//**** 导出用户标签历史详情数据 ****
export function groupUserHistoryData(params) {
  return request({
    url: "/group/export/userHistoryData",
    method: "post",
    data: params,
  });
}

// 导出标签下的用户分布数据
export function groupUserDistributeData(params) {
  return request({
    url: "/group/export/userDistributeData",
    method: "post",
    data: params,
  });
} 