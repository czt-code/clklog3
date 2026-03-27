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

import Layout from '@/layout'
const sysRouter = {
  path: '/meteDate',
  component: Layout,
  redirect: 'noRedirect',
  name: 'meteDate',
  meta: {
    title: '元数据管理',
    icon: 'metadata'
  },
  children: [
    // {
    //   path: 'eventAnalysis',
    //   component: () => import('@/views/meteData/event-analysis/index'),
    //   name: 'eventAnalysis',
    //   meta: { title: '事件分析' }
    // },
    {
      path: 'manage',
      component: () => import('@/views/meteData/manage/index'),
      name: 'manage',
      meta: { title: '元事件' }
    },
    {
      path: 'eventAttribute',
      component: () => import('@/views/meteData/event-prototype/index'),
      name: 'eventAttribute',
      meta: { title: '事件属性' }
    }, 
    {
      path: 'userAttribute',
      component: () => import('@/views/meteData/user-prototype/index.vue'),
      name: 'userAttribute',
      meta: { title: '用户属性' }
    }, 
    {
      path: 'publicAttribute',
      component: () => import('@/views/meteData/public-attribute/index.vue'),
      name: 'publicAttribute',
      meta: { title: '公共属性' }
    } 
  ]
}

export default sysRouter
