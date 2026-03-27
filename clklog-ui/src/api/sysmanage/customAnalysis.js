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
// 自定义分析
export function customAnalysisApi(params) {
  return request({
    url: "/eventanalysis/customAnalysis",
    method: "post",
    data: params,
  });
}

// 获取查询漏斗的id
export function funnelAnalysisApi(params) {
  return request({
    url: "/eventanalysis/funnelAnalysis",
    method: "post",
    data: params,
  });
}
// 异步任务
export function taskRueryApi(params) {
  return request({
    url: "/task/query",
    method: "post",
    data: params,
  });
}
// 最终结果
export function taskFetchApi(params) {
  return request({
    url: "/task/fetch",
    method: "post",
    data: params,
  });
}