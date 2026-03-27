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

/*
 * Licensed under the Apache License, Version 2.0 Copyright 2017 Tabix LLC,Igor Strykhar and other contributors
 */

(() => {
    "use strict";

    var smi2 = (window.smi2 = window.smi2 || {});
    smi2.app = {
        name: "SMI2",
        version: window.TabixVersion || "",
        buildDate: window.TabixBuildDate || ""
    };
    // icon动态设置
    let link = document.createElement("link");
    link.rel = "icon";
    link.href = window.config.appPath
        ? `tabix${window.config.appPath}icon.png`
        : "tabix/assets/images/icon.png";
    document.getElementsByTagName("head")[0].appendChild(link);
    // External libs connection
    angular.module(smi2.app.name, [
        // bower install ng-scrollbars --save
        // bower install fun-metis-menu --save
        // bower uninstall ngAnimate --save

        "ui.router",
        "LocalStorageModule",
        "angularScreenfull",
        "ui.ace",
        "ngScrollbars",
        "angularResizable",
        "ngSanitize",
        "ngMaterial",
        "funMetisMenu",
        "ngCsv",
        "cfp.hotkeys",
        "ngHandsontable",
        "ngCsvImport",
        "gridstack-angular",
        "ngCookies"
    ]);
})();
