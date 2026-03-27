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

const componentsRouter = {
  path: "/visitorAnalysis",
  component: Layout,
  redirect: "noRedirect",
  name: "visitorAnalysis",
  meta: {
    title: "访客分析",
    icon: "visitor",
  },
  children: [
    {
      path: "newoldVisitor",
      component: () =>
        import("@/views/visitor-analysis/newOld-visitor-analysis"),
      name: "newoldVisitor",
      meta: { title: "新老访客" },
    },
    {
      path: "regional",
      component: () => import("@/views/visitor-analysis/regional-analysis"),
      name: "regional",
      meta: { title: "地域分析" },
    },
    {
      path: "sourceWeb",
      component: () => import("@/views/visitor-analysis/sourceWeb-analysis"),
      name: "sourceWebAnalysis",
      meta: { title: "来源网站" },
    },
    {
      path: "channel",
      component: () => import("@/views/visitor-analysis/channel-analysis/index.vue"),
      name: "channel",
      meta: { title: "渠道分析" },
    },
    {
      path: "equipment",
      component: () => import("@/views/visitor-analysis/equipment-analysis/index.vue"),
      name: "equipment",
      meta: { title: "设备分析" },
    },
  ],
};

export default componentsRouter;
