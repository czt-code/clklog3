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

((angular, smi2) => {
    'use strict';

    angular.module(smi2.app.name).service('ThemeService', ThemeService);
    ThemeService.$inject = ['localStorageService','$state'];

    /**
     * @ngdoc service
     * @name smi2.service:ThemeService
     * @description Theme service
     */
    function ThemeService(localStorageService,$state) {

        const themeName = localStorageService.get('themeName') || 'dark';
        const list = [{
            isDark: false,
            name: 'light',
            title: 'Light theme'
        }, {
            isDark: true,
            name: 'dark',
            title: 'Dark theme'
        }];
        let theme = list.find((item) => (item.name == themeName)) || list[1];
        if (theme.isDark) {
            angular.element('body').addClass('dark');
        }
        this.isDark = () => {
            return theme.isDark;
        };
        this.get = () => {
            return theme;
        };
        return {
            isDark: () => theme.isDark,
            list,
            set: (name) => {
                console.warn(name,themeName);
                        if (name != themeName) {
                            console.log("localStorageService.set('themeName', ",name);
                            localStorageService.set('themeName', name);
                            // location.href = location.href;
                            $state.reload();
                            window.location.reload();
                        }
                    },
                    get : () => {

                    },
            theme: theme.name,themeObject: theme,

        };
        //
        //
        //
        // };
    }
})(angular, smi2);
