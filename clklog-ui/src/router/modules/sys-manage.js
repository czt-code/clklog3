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

import Layout from "@/layout";

const sysRouter = {
  path: "/sysManage",
  component: Layout,
  redirect: "noRedirect",
  name: "sysManage",
  meta: {
    title: "系统管理",
    icon: "setting",
  },
  children: [
    {
      path: "globalSetting",
      component: () => import("@/views/sys-manage/global-setting"),
      name: "globelsetting",
      meta: { title: "全局设置" },
    },
    {
      path: "appManage",
      component: () => import("@/views/sys-manage/app-manage"),
      name: "appmanage",
      meta: { title: "项目管理" },
    },
    {
      path: "sysLog",
      component: () => import("@/views/sys-manage/sys-log"),
      name: "sysLog",
      meta: { title: "日志汇总" },
    },
  ],
};

export default sysRouter;
