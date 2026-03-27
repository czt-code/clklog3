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

import "babel-polyfill";

import Vue from "vue";
import Cookies from "js-cookie";

import "normalize.css/normalize.css";

import Element from "element-ui";
import "./styles/element-variables.scss";

import "@/styles/index.scss";

import App from "./App";
import store from "./store";
import router from "./router";

import "./icons";
import "./permission";
import "./utils/error-log";

import * as filters from "./filters";

import echarts from "echarts";
Vue.prototype.$echarts = echarts;
// pdf生成方式
import htmlToPdf from './utils/htmlToPdf'
Vue.use(htmlToPdf)

import { sharedText } from '@/components/pointFont/index';
Vue.prototype.$sharedText = sharedText;
// import 'default-passive-events'  //在ascroll中添加了非被动事件侦听器-阻塞“mousewheel”事件考虑将事件处理程序标记为“passive”以使页面更具响应性。
Vue.directive("loadmore", {
  bind(el, binding) {
      // 获取element-ui定义好的scroll盒子
      let select_dom = el.querySelector(".el-select-dropdown .el-select-dropdown__wrap");
      select_dom.addEventListener("scroll", function () {
          const CONDITION = this.scrollHeight - this.scrollTop <= this.clientHeight;
          if (CONDITION) {
              binding.value();
          }
      });
  }}
);
// if (process.env.NODE_ENV === 'production') {
const { mockXHR } = require("../mock");
mockXHR();
// }

Vue.use(Element, {
  size: Cookies.get("size") || "medium", // set element-ui default size
  // locale: enLang // 如果使用中文，无需设置，请删除
});

// register global utility filters
Object.keys(filters).forEach((key) => {
  Vue.filter(key, filters[key]);
});

Vue.config.productionTip = false;
new Vue({
  el: "#app",
  router,
  store,
  render: (h) => h(App),
  beforeCreate() {
    Vue.prototype.$bus = this;
  },
});
