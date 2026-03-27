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

import request from "@/utils/requestManage";

// 属性 分页获取基本属性列表
export function getPageListApi(params) {
  return request({
    url: "/normal/property/getPageList",
    method: "post",
    data: params,
  });
}
// 获取基本属性分组列表
export function getGroupNameListApi(params) {
  return request({
    url: "/normal/property/getGroupNameList",
    method: "post",
    data: params,
  });
}
// 获取基本属性标签列表
export function getTagListApi(params) {
  return request({
    url: "/normal/property/getTagList",
    method: "post",
    data: params,
  });
}
// 新增
export function addApi(params) {
  return request({
    url: "/normal/property/add",
    method: "post",
    data: params,
  });
}
// 删除
export function deleteApi(params) {
  return request({
    url: "/normal/property/delete",
    method: "post",
    data: params,
  });
}
// 编辑
export function editApi(params) {
  return request({
    url: "/normal/property/edit",
    method: "post",
    data: params,
  });
}
// 获取基本属性详情
export function getApi(params) {
  return request({
    url: "/normal/property/get",
    method: "post",
    data: params,
  });
}
