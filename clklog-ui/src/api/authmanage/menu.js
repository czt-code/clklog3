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

import request from '@/utils/requestAuthManage'
export function loadMenu(params) {
    return request({
        url: '/menu/load',
        method: 'post',
        data: params
    })
}

export function deleteMenu(params) {
    return request({
        url: '/menu/delete',
        method: 'post',
        data: params
    })
}


export function editMenu(params) {
    return request({
        url: '/menu/edit',
        method: 'post',
        data: params
    })
}


export function addMenu(params) {
    return request({
        url: '/menu/add',
        method: 'post',
        data: params
    })
}


export function getMenu(params) {
    return request({
        url: '/menu/get',
        method: 'post',
        data: params
    })
}

