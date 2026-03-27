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
  path: '/authManage',
  component: Layout,
  redirect: 'noRedirect',
  name: 'authManage',
  meta: {
    title: '权限管理',
    icon: 'setting'
  },
  children: [
    {
      path: 'portal',
      component: () => import('@/views/auth-manage/Application'),
      name: 'portal',
      meta: { title: '门户管理' }
    },
    {
      path: 'user',
      component: () => import('@/views/auth-manage/User'),
      name: 'user',
      meta: { title: '用户管理' }
    },
    {
      path: 'role',
      component: () => import('@/views/auth-manage/Role'),
      name: 'role',
      meta: { title: '角色管理' }
    },
    {
      path: 'menu',
      component: () => import('@/views/auth-manage/Menu'),
      name: 'menu',
      meta: { title: '菜单管理' }
    }
  ]
}

export default sysRouter
