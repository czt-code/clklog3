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

    /**
     * @ngdoc controller
     * @name smi2.controller:Run
     * @description Main APP controller
     */
    angular.module(smi2.app.name).run([
        "$rootScope",
        "$state",
        "$mdTheming",
        "ThemeService",
        "localStorageService",
        ($rootScope, $state, $mdTheming, ThemeService, localStorageService) => {
            $rootScope.breadcrumbs = [];
            $rootScope.currentDatabase = null;

            // Провеярю в чем ошибка перехода на state
            var stateChangeErrorUnbind = $rootScope.$on(
                "$stateChangeError",
                (toState, toParams, fromState, fromParams, error, reason) => {
                    if (reason == "notAuthorized") {
                        $state.go("login");
                    }
                }
            );
            // Требование JSlinter'a (((
            $rootScope.$on("$destroy", () => stateChangeErrorUnbind);
            let logoLabel = window.config.copyRight
                ? window.config.copyRight + " - "
                : "";
            
            window.document.title = logoLabel + "自定义SQL查询";
            // window.document.title="ClkLog1- 自定义SQL查询";
            // window.document.title="Tabix.IO ["+window.TabixBuildDate+"]";

            $rootScope.sqlLog = localStorageService.get("sqlLog") || [];
            $rootScope.$watch("sqlLog", d => {
                localStorageService.set("sqlLog", d);
            });
            $rootScope.isInitDatabaseStructure = false;

            $rootScope.sidebar = {
                letf_resizable_width: 200,
                clickLetfResizable: function() {
                    if ($rootScope.sidebar.letf_resizable_width < 10) {
                        $rootScope.sidebar.letf_resizable_width = 200;
                    } else {
                        $rootScope.sidebar.letf_resizable_width = 0;
                    }
                }
            };
        }
    ]);
})();
