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

import axios from "axios";
import { MessageBox, Message } from "element-ui";
import store from "@/store";
import Router from "@/router";
import { getToken } from "@/utils/auth";
import { set } from "nprogress";
const service = axios.create({
  baseURL: "",
  timeout: 5000,
});
service.interceptors.request.use(
  (config) => {
    if (store.getters.token) {
      config.headers["X-Token"] = getToken();
      config.headers["Authorization"] = "Bearer " + getToken(); // 让每个请求携带自定义token 请根据实际情况自行修改
    }
    if (config.method === "post" || config.method === "put") {
      if (!config.headers["Content-Type"]) {
        config.headers["Content-Type"] = "application/json;";
      }
      if (process.env.NODE_ENV == "development") {
        config.url = "/DEV-API" + config.url;
      } else {
        // production
        config.url = window.globalConfig.BASE_API + config.url;
      }
    }
    return config;
  },
  (error) => {
    console.log(error);
    return Promise.reject(error);
  }
);
let isLoggingOut = false; // 添加标志位，防止死循环
service.interceptors.response.use(
  async (response) => {
    const res = response.data;
    if (res.code == 403) {
      if (!isLoggingOut) {
        // 检查标志位
        isLoggingOut = true; // 设置标志位为 true
        store.dispatch("user/logout").then(() => {
          setTimeout(() => {
            Router.push({ path: "/login" });
            isLoggingOut = false; // 重置标志位
          }, 400);
        });
      }
      return; // 直接返回，避免继续处理
    }
    // 漏斗分析提示报错不进行弹框输出
    if (Router.history.current.path === "/mete/funnelAnalysis") {
      if (res.code != 200) {
        return res;
      }
    }

    // 统一处理报错信息
    if (res.code !== 200) {
      let confitUrl = response.config.url;
      // 自定义分析 定义模型错误
      if (confitUrl.includes("/eventanalysis/customAnalysis")) {
        Message({
          message:
            res.message ||
            res.msg ||
            "自定义分析查询模型错误，请检查并修改查询模型后重新进行分析。",
          type: "error",
          duration: 5 * 1000,
        });
        return;
      }
      // 统一报错信息
      Message({
        message: res.message || res.msg || "Error",
        type: "error",
        duration: 5 * 1000,
      });

      if (res.code === 50008 || res.code === 50012 || res.code === 50014) {
        MessageBox.confirm(
          "You have been logged out, you can cancel to stay on this page, or log in again",
          "Confirm logout",
          {
            confirmButtonText: "Re-Login",
            cancelButtonText: "Cancel",
            type: "warning",
          }
        ).then(() => {
          store.dispatch("user/resetToken").then(() => {
            location.reload();
          });
        });
      }
      return Promise.reject(new Error(res.message || res.msg || "Error"));
    } else {
      return res;
    }
  },
  (error) => {
    if (Router.history.current.path === "/mete/funnelAnalysis") {
      if (res.code != 200) {
        return console.log("漏斗接口报错");
      }
    }
    Message({
      message: error.message || error.msg || "Error",
      type: "error",
      duration: 5 * 1000,
    });
    return Promise.reject(error);
  }
);
export default service;
