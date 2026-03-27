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

import request from "@/utils/request";
// 分页获取用户访问明细
export function getUserList(params) {
  return request({
    url: "/user/getUserList",
    method: "post",
    data: params,
  });
}
// 获取用户基本信息 
export function getUserDetailInfo(params) {
  return request({
    url: "/user/getUserDetailInfo",
    method: "post",
    data: params,
  });
}
// 分页获取用户单次访问的页面明细 
export function getUserSessionUriList(params) {
  return request({
    url: "/user/getUserSessionUriList",
    method: "post",
    data: params,
  });
}
// 分页获取用户访问明细 
export function getUserSessionList(params) {
  return request({
    url: "/user/getUserSessionList",
    method: "post",
    data: params,
  });
}
// 获取用户属性 
export function getUserProp(params) {
  return request({
    url: "/user/getUserProp",
    method: "post",
    data: params,
  });
}

