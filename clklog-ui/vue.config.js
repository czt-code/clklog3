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

"use strict";
require("babel-polyfill");
let version = "$clklogVersion";

let AUTHMANAGE, MANAGE, DEVAPI, UPSAPI;
// 配置代理地本地代理地址
function setProxy(env) {
  if (env === "prod") {
    //生产环境代理地址配置
    UPSAPI = "http://YOUR_DOMAIN/api/ups-api"; // 配置ups-api代理地址
    AUTHMANAGE = "http://YOUR_DOMAIN/api/authmanage"; // 配置authmanage-api代理地址
    MANAGE = "http://YOUR_DOMAIN/api/manage"; // 配置manage-api代理地址
    DEVAPI = "http://YOUR_DOMAIN/api"; // 配置基础api代理地址
  } else {
    //测试环境代理地址配置
    UPSAPI = "http://YOUR_DOMAIN/api/ups-api";
    AUTHMANAGE = "http://YOUR_DOMAIN/api/authmanage";
    MANAGE = "http://YOUR_DOMAIN/api/manage";
    DEVAPI = "http://YOUR_DOMAIN/api/";
  }
}
//切换环境
setProxy("dev");

const path = require("path");
const defaultSettings = require("./src/settings.js");

function resolve(dir) {
  return path.join(__dirname, dir);
}
const name = "";
const port = process.env.port || process.env.npm_config_port || 9527; // dev port
module.exports = {
  publicPath: "/",
  outputDir: "dist",
  assetsDir: "static",
  // publicPath: "",
  // assetsDir: "./assets",
  lintOnSave: false,
  productionSourceMap: false,
  devServer: {
    port: port,
    open: true,
    overlay: {
      warnings: false,
      errors: true,
    },
    proxy: {
      "/DEV-API-UPSAPI": {
        target: UPSAPI,
        changeOrigin: true,
        pathRewrite: {
          "^/DEV-API-UPSAPI": "",
        },
      },
      "/DEV-API-AUTHMANAGE": {
        target: AUTHMANAGE,
        changeOrigin: true,
        pathRewrite: {
          "^/DEV-API-AUTHMANAGE": "",
        },
      },
      "/DEV-API-MANAGE": {
        target: MANAGE,
        changeOrigin: true,
        pathRewrite: {
          "^/DEV-API-MANAGE": "",
        },
      },
      "/DEV-API": {
        target: DEVAPI, // 配置基础api代理地址
        changeOrigin: true, // 是否支持跨域
        pathRewrite: {
          "^/DEV-API": "", // 重写路径：去掉路径中开头的 '/api'
        },
      },
    },
  },
  configureWebpack: {
    name: name,
    resolve: {
      alias: {
        "@": resolve("src"),
      },
    },
  },
  chainWebpack(config) {
    config.plugin("define").tap((args) => {
      args[0] = {
        ...args[0],
        "process.env.clklogVersion": JSON.stringify(version),
      };
      return args;
    });
    config.plugin("preload").tap(() => [
      {
        rel: "preload",
        fileBlacklist: [/\.map$/, /hot-update\.js$/, /runtime\..*\.js$/],
        include: "initial",
      },
    ]);

    config.plugins.delete("prefetch");

    // set svg-sprite-loader
    config.module.rule("svg").exclude.add(resolve("src/icons")).end();
    config.module
      .rule("icons")
      .test(/\.svg$/)
      .include.add(resolve("src/icons"))
      .end()
      .use("svg-sprite-loader")
      .loader("svg-sprite-loader")
      .options({
        symbolId: "icon-[name]",
      })
      .end();

    config.when(process.env.NODE_ENV !== "development", (config) => {
      config
        .plugin("ScriptExtHtmlWebpackPlugin")
        .after("html")
        .use("script-ext-html-webpack-plugin", [
          {
            // `runtime` must same as runtimeChunk name. default is `runtime`
            inline: /runtime\..*\.js$/,
          },
        ])
        .end();
      config.optimization.splitChunks({
        chunks: "all",
        cacheGroups: {
          libs: {
            name: "chunk-libs",
            test: /[\\/]node_modules[\\/]/,
            priority: 10,
            chunks: "initial", // only package third parties that are initially dependent
          },
          elementUI: {
            name: "chunk-elementUI", // split elementUI into a single package
            priority: 20, // the weight needs to be larger than libs and app or it will be packaged into libs or app
            test: /[\\/]node_modules[\\/]_?element-ui(.*)/, // in order to adapt to cnpm
          },
          commons: {
            name: "chunk-commons",
            test: resolve("src/components"), // can customize your rules
            minChunks: 3, //  minimum common number
            priority: 5,
            reuseExistingChunk: true,
          },
        },
      });
      config.optimization.runtimeChunk("single");
    });
  },
  transpileDependencies: process.env.NODE_ENV === "development" ? ["*"] : [],
};
