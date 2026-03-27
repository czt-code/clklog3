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
import yhfx from "@/assets/images/yhfx.png";
const nestedRouter = {
  path: "/userbehavior",
  component: Layout,
  redirect: "/userbehavior/activeUsers",
  name: "userbehavior",
  alwaysShow: true,
  meta: {
    title: "用户分析",
    icon: "userBehavior",
  },
  children: [
    {
      path: "userBehavior",
      component: () => import("@/views/user-behavior/behaviorAnalysis/index"),
      name: "userBehavior",
      meta: { title: "用户画像" },
    },

    {
      path: "activeUsers",
      name: "activeUsers",
      component: () => import("@/views/user-behavior/activeUsers/index.vue"),
      meta: { title: "活跃用户分析" },
    },
    {
      path: "loyaltyAnalysis",
      name: "loyaltyAnalysis",
      component: () =>
        import("@/views/user-behavior/loyaltyAnalysis/index.vue"),
      meta: { title: "忠诚度分析" },
    },
    {
      path: "retainedUsers",
      name: "retainedUsers",
      component: () => import("@/views/user-behavior/retainedUsers/index.vue"),
      meta: { title: "流失/留存用户" },
    },
    {
      path: "silentUsers",
      name: "silentUsers",
      component: () => import("@/views/user-behavior/silentUsers/index.vue"),
      meta: { title: "回流/沉默用户" },
    },
  ],
};

export default nestedRouter;
