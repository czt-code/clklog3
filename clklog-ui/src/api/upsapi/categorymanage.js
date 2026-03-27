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

export function addCategory(params) {
  return request({
    url: '/category/add',
    method: 'post',
    data: params
  })
}

export function editCategory(params) {
  return request({
    url: '/category/edit',
    method: 'post',
    data: params
  })
}

export function dragCategory(params) {
  return request({
    url: '/category/drag',
    method: 'post',
    data: params
  })
}

export function getCategory(params) {
  return request({
    url: '/category/get',
    method: 'post',
    data: params
  })
}

export function deleteCategory(params) {
  return request({
    url: '/category/delete',
    method: 'post',
    data: params
  })
}

export function getListCategory(params) {
  return request({
    // url: '/category/list',
    url: '/category/getList',
    method: 'post',
    data: params
  })
}
// 获取标签分类树并带对应标签
export function getTreeList(params) {
  return request({
    // url: '/category/list',
    url: '/category/getTreeList',
    method: 'post',
    data: params
  })
}