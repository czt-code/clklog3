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
  path: "/access",
  component: Layout,
  redirect: "",
  name: "access",
  alwaysShow: true,
  meta: {
    title: "访问分析",
    icon: "access",
  },
  children: [
    {
      path: "interviewdPage",
      component: () =>
        import("@/views/access-analysis/InterviewedPage/index.vue"),
      name: "interviewdPage",
      redirect: "",
      meta: { title: "受访页面" },
      alwaysShow: true,
      children: [
        {
          path: "visitedPage",
          component: () =>
            import("@/views/access-analysis/InterviewedPage/visitedpage.vue"),
          name: "visitedPage",
          meta: { title: "受访页面分析" },
        },
        {
          path: "treePage",
          component: () =>
            import("@/views/access-analysis/InterviewedPage/treePage.vue"),
          name: "treePage",
          meta: { title: "结构化页面分析" },
        },
        {
          path: "portalpage",
          component: () =>
            import("@/views/access-analysis/InterviewedPage/portalpage.vue"),
          name: "portalpage",
          meta: { title: "入口页分析" },
        },
        {
          path: "exitpage",
          component: () =>
            import("@/views/access-analysis/InterviewedPage/exitpage.vue"),
          name: "exitpage",
          meta: { title: "退出页分析" },
        },
      ],
    },
    {
      path: "searchTerm",
      component: () =>
        import("@/views/access-analysis/searchTerm/index.vue"),
      name: "searchTerm",
      meta: { title: "搜索词" },
      children: [
        {
          path: "siteonSearch",
          component: () =>
            import("@/views/access-analysis/searchTerm/siteonSearch.vue"),
          name: "siteonSearch",
          meta: { title: "站内搜索" },
        },
        {
          path: "siteoutSearch",
          component: () =>
            import("@/views/access-analysis/searchTerm/siteoutSearch.vue"),
          name: "siteoutSearch",
          meta: { title: "站外搜索" },
        },
        
      ],
    },
  ],
};

export default nestedRouter;
