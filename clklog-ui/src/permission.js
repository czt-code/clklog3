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

import router from "./router";
import store from "./store";
import { Message } from "element-ui";
import NProgress from "nprogress"; // progress bar
import "nprogress/nprogress.css"; // progress bar style
import { getToken } from "@/utils/auth"; // get token from cookie
import getPageTitle from "@/utils/get-page-title";

NProgress.configure({ showSpinner: false }); // NProgress Configuration

const whiteList = ["/login", "/auth-redirect"]; // no redirect whitelist

router.beforeEach(async (to, from, next) => {
  // start progress bar
  if (to.path != "/mete/customAnalysis" && to.path != "/mete/funnelAnalysis") {
    NProgress.start();
  }

  // set page title
  document.title = getPageTitle(to.meta.title);

  // determine whether the user has logged in
  const hasToken = getToken();

  if (hasToken) {
    if (to.path === "/login") {
      // if is logged in, redirect to the home page
      const permissionUriRoles = store.getters.permission_uri_routes;
      if (!permissionUriRoles) {
        next({ path: "/" });
        NProgress.done();
        return;
      }
      if (permissionUriRoles[1].indexOf(permissionUriRoles[0]) !== -1) {
        next({ path: permissionUriRoles[1] });
        NProgress.done();
        return;
      }
      next({ path: permissionUriRoles[0] });
      NProgress.done(); // hack: https://github.com/PanJiaChen/vue-element-admin/pull/2939
    } else {
      // determine whether the user has obtained his permission roles through getInfo
      const permissionRoles =
        store.getters.permission_routes &&
        store.getters.permission_routes.length > 0;
      const permissionUriRoles = store.getters.permission_uri_routes;
      if (permissionRoles) {
        if (!permissionUriRoles) {
          next();
          return;
        }
        if (permissionUriRoles.indexOf(to.path) === -1) {
          if (permissionUriRoles.length > 0) {
            if (permissionUriRoles[1].indexOf(permissionUriRoles[0]) !== -1) {
              next({ path: permissionUriRoles[1] });
              return;
            }
            next({ path: permissionUriRoles[0] });
          } else {
            next({ path: "/404" });
          }
        }
        next();
      } else {
        try {
          // get user info
          // note: roles must be a object array! such as: ['admin'] or ,['developer','editor']
          //const { roles } = await store.dispatch('user/getInfo')
          const menuList = store.getters.menuList;
          if (!menuList || menuList.length === 0) {
            throw new Error("getInfo: roles must be a non-null array!");
          }

          // generate accessible routes map based on roles
          //const accessRoutes = await store.dispatch('permission/generateAsyncRoutes', menuList)
          await store.dispatch("permission/generateAsyncRoutes", menuList);

          // dynamically add accessible routes
          //router.addRoutes(accessRoutes)

          // hack method to ensure that addRoutes is complete
          // set the replace: true, so the navigation will not leave a history record
          if (!permissionUriRoles) {
            next();
            return;
          }
          if (permissionUriRoles.indexOf(to.path) === -1) {
            if (permissionUriRoles.length > 0) {
              next({ path: permissionUriRoles[0] });
            } else {
              next({ path: "/404" });
            }
          }
          next({ ...to, replace: true });
        } catch (error) {
          // remove token and go to login page to re-login
          await store.dispatch("user/resetToken");
          Message.error(error || "Has Error");
          next(`/login?redirect=${to.path}`);
          NProgress.done();
        }
      }
    }
  } else {
    /* has no token*/
    if (whiteList.indexOf(to.path) !== -1) {
      // in the free login whitelist, go directly
      next();
    } else {
      // other pages that do not have permission to access are redirected to the login page.
      next(`/login?redirect=${to.path}`);
      NProgress.done();
    }
  }
});

router.afterEach(() => {
  // finish progress bar
  NProgress.done();
});
