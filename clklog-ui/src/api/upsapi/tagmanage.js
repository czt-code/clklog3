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

export function getlistpage(params) {
  return request({
    // url: "/tag/getlistpage",
    url: "/tag/getPageList",
    method: "post",
    data: params,
  });
}
export function add(params) {
  return request({
    url: "/tag/add",
    method: "post",
    data: params,
  });
}
export function get(params) {
  return request({
    url: "/tag/get",
    method: "post",
    data: params,
  });
}
export function tagDelete(params) {
  return request({
    url: "/tag/delete",
    method: "post",
    data: params,
  });
}
export function edit(params) {
  return request({
    url: "/tag/edit",
    method: "post",
    data: params,
  });
}
export function tagstatus(params) {
  return request({
    url: "/tag/status",
    method: "post",
    data: params,
  });
}
// 获取标签历史详情分页
export function getHistoryDataPageList(params) {
  return request({
    url: "/tag/getHistoryDataPageList",
    method: "post",
    data: params,
  });
}

// 分页获取人数分布的用户列表
export function getUserPageList(params) {
  return request({
    url: "/tag/getUserPageList",
    method: "post",
    data: params,
  });
}

// 获取用户的全部标签和标签值
export function getUserDistributeStats(params) {
  return request({
    url: "/tag/getUserDistributeStats",
    method: "post",
    data: params,
  });
}
// 获取用户的全部标签和标签值
export function getTagValueList(params) {
  return request({
    url: "/userPortrait/getTagValueList",
    method: "post",
    data: params,
  });
}

// 获取标签历史按天统计
export function getHistoryDataByDay(params) {
  return request({
    url: "/tag/getHistoryDataByDay",
    method: "post",
    data: params,
  });
}
// 验证标识是否存在
export function check(params) {
  return request({
    url: "/tag/check",
    method: "post",
    data: params,
  });
}
// 运行标签
export function tagNow(params) {
  return request({
    url: "/tag/tagNow",
    method: "post",
    data: params,
  });
}
// 预估结果
export function estimate(params) {
  return request({
    url: "/tag/estimate",
    method: "post",
    data: params,
  });
}
//**** 导出用户标签历史详情数据 ****
export function tagUserHistoryData(params) {
  return request({
    url: "/tag/export/userHistoryData",
    method: "post",
    data: params,
  });
}

// 导出标签下的用户分布数据
export function tagUserDistributeData(params) {
  return request({
    url: "/tag/export/userDistributeData",
    method: "post",
    data: params,
  });
}

export function exportJobGetList(params) {
  return request({
    url: "/exportJob/getList",
    method: "post",
    data: params,
  });
}
export function exportJobDelete(params) {
  return request({
    url: "/exportJob/delete",
    method: "post",
    data: params,
  });
}
