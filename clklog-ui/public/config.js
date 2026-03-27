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

window.globalConfig = {
  // 接口地址配置
  BASE_API: "http://localhost/api", //clklog-api接口应用路径
  BASE_API_MANAGE: "http://localhost/api/manage", //clklog-manage-api接口应用路径
  BASE_API_AUTHMANAGE: "http://localhost/api/authmanage", //clklog-manage-api接口应用路径
  BASE_API_UPSAPI: "http://localhost/api/ups-api", //clklog-ups-api接口访问路径

  clklog_api_load_maxtime: 120, //漏斗分析数据量大时 接口请求轮询最大时间配置参数/秒
  is_clklog_demo_environment: false, //演示环境true 不可操作
  copyRight: "ClkLog", //系统名称
  appPath: "/", //clklog-ui应用路径，用于配置logo等图片引用地址;eg:'/clklog/'
  copyRightUrl: "https://clklog.com/#/introduce", //系统外链官网
  isDebug: false, //用户管理是否开启调试模式
};
