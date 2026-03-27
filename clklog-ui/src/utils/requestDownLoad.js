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
import { getToken } from "@/utils/auth";
const service = axios.create({
  baseURL: "",
  timeout: 5000, // request timeout
});
service.interceptors.request.use(
  (config) => {
    if (store.getters.token) {
      config.headers["X-Token"] = getToken();
      config.headers["Authorization"] = "Bearer " + getToken(); // 让每个请求携带自定义token 请根据实际情况自行修改
    }
    const isMock = config.url.includes("/vue-element-admin/user");
    if ((config.method === "post" || config.method === "put") && !isMock) {
      if (!config.headers["Content-Type"]) {
        config.headers["Content-Type"] = "application/json;";
      }
      let substring = "/exportJob/download";
      if (process.env.NODE_ENV == "development") {
        // if (config.url.includes(substring) || config.url.includes("/group/")) {
        if (config.url == substring) {
          config.url = "/DEV-API-UPSAPI" + config.url;
        } else {
          config.url = "/DEV-API" + config.url;
        }
      } else {
        // if (config.url.includes(substring) || config.url.includes("/group/")) {
        if (config.url == substring) {
          config.url = window.globalConfig.BASE_API_UPSAPI + config.url;
        } else {
          config.url = window.globalConfig.BASE_API + config.url;
        }
      }
    }
    return config;
  },
  (error) => {
    console.log(error); // for debug
    return Promise.reject(error);
  }
);
let isLoggingOut = false; // 添加标志位，防止死循环
service.interceptors.response.use(
  (res) => {
    if (res.status != 200) {
      if (res.status == 403) {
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
      Message({
        message: res.statusText || res.msg || "Error",
        type: "error",
        duration: 5 * 1000,
      });
      return Promise.reject(new Error(res.statusText || "Error"));
    } else {
      return res;
    }
  },
  (error) => {
    Message({
      message: error.statusText || error.msg || "Error",
      type: "error",
      duration: 5 * 1000,
    });
    return Promise.reject(error);
  }
);

export default service;
