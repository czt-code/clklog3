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
// 获取群画像列表
export function getlistpage(params) {
  return request({
    url: "/groupPortrait/getPageList",
    method: "post",
    data: params,
  });
}
// 编辑群画像更新方式
export function editUpdateMet(params) {
  return request({
    url: "/groupPortrait/edit",
    method: "post",
    data: params,
  });
}
//添加群画像
export function add(params) {
  return request({
    url: "/groupPortrait/add",
    method: "post",
    data: params,
  });
}

// 获取群画像
export function get(params) {
  return request({
    url: "/groupPortrait/get",
    method: "post",
    data: params,
  });
}
// 更新群画像
export function update(params) {
  return request({
    url: "/groupPortrait/update",
    method: "post",
    data: params,
  });
}
// 更新对比人群画像
export function updatecontrast(params) {
  return request({
    url: "/groupPortrait/contrast/update",
    method: "post",
    data: params,
  });
}
// 添加对比群画像
export function addcontrast(params) {
  return request({
    url: "/groupPortrait/contrast/add",
    method: "post",
    data: params,
  });
}
// 获取对比群画像列表
export function getlistcontrast(params) {
  return request({
    url: "/groupPortrait/contrast/getList",
    method: "post",
    data: params,
  });
}
// 获取对比群画像
export function getcontrast(params) {
  return request({
    url: "/groupPortrait/contrast/get",
    method: "post",
    data: params,
  });
}
// 删除对比群画像
export function deletecontrast(params) {
  return request({
    url: "/groupPortrait/contrast/delete",
    method: "post",
    data: params,
  });
}

// 删除画像
export function groupPortraitdelete(params) {
  return request({
    url: "/groupPortrait/portrait/delete",
    method: "post",
    data: params,
  });
}
export function portraitListDelete(params) {
  return request({
    url: "/groupPortrait/delete",
    method: "post",
    data: params,
  });
}
// 添加画像信息
export function addportrait(params) {
  return request({
    url: "/groupPortrait/portrait/add",
    method: "post",
    data: params,
  });
}

// 编辑画像信息
export function editportrait(params) {
  return request({
    url: "/groupPortrait/portrait/edit",
    method: "post",
    data: params,
  });
}
// 删除画像信息
export function deleteportrait(params) {
  return request({
    url: "/groupPortrait/portrait/delete",
    method: "post",
    data: params,
  });
}

// 获取画像信息列表
export function getlistportrait(params) {
  return request({
    url: "/groupPortrait/portrait/getList",
    method: "post",
    data: params,
  });
}

// 获取群画像分布
export function getDistribution(params) {
  return request({
    url: "/groupPortrait/portrait/getDistribution",
    method: "post",
    data: params,
  });
}
// 获取群画像对比数据
export function getComparison(params) {
  return request({
    url: "/groupPortrait/getComparison",
    method: "post",
    data: params,
  });
}
// 预估结果
export function estimate(params) {
  return request({
    url: "/groupPortrait/estimate",
    method: "post",
    data: params,
  });
}
// 手动更新
export function portraitTagNow(params) {
  return request({
    url: "/groupPortrait/tagNow",
    method: "post",
    data: params,
  });
}
// 手动更新
export function groupPortraitCopy(params) {
  return request({
    url: "/groupPortrait/copy",
    method: "post",
    data: params,
  });
}
