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

import router, { asyncRoutes, constantRoutes, resetRouter } from "@/router";
import Layout from "@/layout";

/**
 * Use meta.role to determine if the current user has permission
 * @param roles
 * @param route
 */
// function hasPermission(roles, route) {
//   if (route.meta && route.meta.roles) {
//     return roles.some(role => route.meta.roles.includes(role))
//   } else {
//     return true
//   }
// }
function isHttpOrHttps(url) {
  return url.startsWith("http://") || url.startsWith("https://");
}
// 将菜单数据转换为路由格式
function convertToRoutes(menuList) {
  //读取第一个菜单的第一个子菜单的路径，作为重定向路径
  let redirect = "noRedirect";
  if (menuList.length > 0) {
    if (menuList[0].children && menuList[0].children.length > 0) {
      redirect = menuList[0].path + menuList[0].children[0].path;
    }
  }
  let routes = [];
  menuList.map((item) => {
    if (item.componentUri === "Layout") {
      let childrenRoutes = item.children && convertToRoutes(item.children);
      // console.log(item,"path父类---")
      let route = {
        alwaysShow: false,
        path: item.path,
        name: item.component,
        component: Layout,
        redirect: redirect,
        meta: {
          title: item.name, // 可以用于ElementUI的面包屑和标签页显示
          icon: item.icon, // 假设有图标字段，可选
        },
        hidden: item.hidden,
        //children: item.children && convertToRoutes(item.children), // 递归处理子菜单
      };
      if (childrenRoutes && childrenRoutes.length > 0) {
        // 设置用户管理模块重定向， 因为接口暂不支持 redirect,
        const redirectMap = {
          userTag: "userTag/list",
          userGroup: "userGroup/list",
          userportrait: "userportrait/list",
        };
        childrenRoutes.forEach((item) => {
          if (redirectMap[item.name]) {
            item.redirect = redirectMap[item.name];
          }
        });
        route.children = childrenRoutes;
      }
      routes.push(route);
    } else {
      let newPath = item.path;

      if (item.externalLink) {
        if (!isHttpOrHttps(item.path)) {
          newPath = window.location.origin + item.path;
        }
      }
      let childrenRoutes = item.children && convertToRoutes(item.children);
      let route = {
        path: newPath,
        name: item.component,
        component: (resolve) =>
          require([`@/views${item.componentUri}`], resolve),
        meta: {
          title: item.name, // 可以用于ElementUI的面包屑和标签页显示
          icon: item.icon, // 假设有图标字段，可选
        },
        hidden: item.hidden,
        //children: item.children && convertToRoutes(item.children), // 递归处理子菜单
      };
      if (childrenRoutes && childrenRoutes.length > 0) {
        route.children = childrenRoutes;
      }
      routes.push(route);
    }
  });
  return routes;
}

// 将菜单数据转换为路由列表
function convertToUriRoutes(menuList) {
  let uriRoutes = [];
  menuList.map((item) => {
    if (item.componentUri !== "Layout") {
      uriRoutes.push(item.uriPath);
    }
    if (item.children) {
      uriRoutes = uriRoutes.concat(convertToUriRoutes(item.children));
    }
  });
  return uriRoutes;
}

/**
 * Filter asynchronous routing tables by recursion
 * @param routes asyncRoutes
 * @param roles
 */
export function filterAsyncRoutes(routes, roles) {
  const res = [];
  routes.forEach((route) => {
    const tmp = { ...route };
    if (hasPermission(roles, tmp)) {
      if (tmp.children) {
        tmp.children = filterAsyncRoutes(tmp.children, roles);
      }
      res.push(tmp);
    }
  });

  return res;
}

const state = {
  routes: [],
  addRoutes: [],
  uriRoutes: JSON.parse(localStorage.getItem("uriRoutes")),
};

const mutations = {
  SET_ROUTES: (state, routes) => {
    resetRouter();
    state.addRoutes = routes;
    state.routes = constantRoutes.concat(routes);
    const originalWarn = console.warn;
    console.warn = () => {};
    router.addRoutes(routes);
    console.warn = originalWarn;
  },
};

const actions = {
  generateRoutes({ commit }, roles) {
    return new Promise((resolve) => {
      let accessedRoutes;
      if (roles.includes("admin")) {
        accessedRoutes = asyncRoutes || [];
      } else {
        accessedRoutes = filterAsyncRoutes(asyncRoutes, roles);
      }
      commit("SET_ROUTES", accessedRoutes);
      resolve(accessedRoutes);
    });
  },

  //根据菜单列表生成动态路由
  generateAsyncRoutes({ commit }, menuList) {
    localStorage.setItem("menuList", JSON.stringify(menuList));
    return new Promise((resolve) => {
      let accessedRoutes = [];
      accessedRoutes = convertToRoutes(menuList);
      let uriRoutes = [];
      uriRoutes = convertToUriRoutes(menuList);
      uriRoutes.push("/404");
      uriRoutes.push("/401");
      uriRoutes.push("/redirect");
      uriRoutes.push("/login");
      uriRoutes.push("/auth-redirect");
      state.uriRoutes = uriRoutes;
      localStorage.setItem("uriRoutes", JSON.stringify(uriRoutes));
      commit("SET_ROUTES", accessedRoutes);
      resolve(accessedRoutes);
    });
  },
};

export default {
  namespaced: true,
  state,
  mutations,
  actions,
};
