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
  path: "/meta",
  component: Layout,
  redirect: "noRedirect",
  name: "meta",
  meta: {
    title: "事件分析",
    icon: "summary",
  },
  children: [
    {
      path: "/meteDate",
      component: () =>
        import("@/views/meteData/index"),
      redirect: "noRedirect",
      name: "meteDate",
      meta: {
        title: "元数据管理",
      },
      children: [
        {
          path: "manage",
          component: () => import("@/views/meteData/manage/index"),
          name: "manage",
          meta: { title: "元事件" },
        },
        {
          path: "eventAttribute",
          component: () => import("@/views/meteData/event-prototype/index"),
          name: "eventAttribute",
          meta: { title: "事件属性" },
        },
        {
          path: "userAttribute",
          component: () => import("@/views/meteData/user-prototype/index.vue"),
          name: "userAttribute",
          meta: { title: "用户属性" },
        },
      ],
    },
    {
      path: "eventAnalysis",
      component: () => import("@/views/analysis-modules/event-analysis/index"),
      name: "eventAnalysis",
      meta: { title: "数据统计" },
    },
    {
      path: "logAnalysis",
      component: () => import("@/views/analysis-modules/log-analysis/index"),
      name: "logAnalysis",
      meta: { title: "日志查询" },
    },
  ],
};

export default sysRouter;