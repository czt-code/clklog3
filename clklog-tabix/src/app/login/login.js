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



(function (angular, smi2) {
    'use strict';

    angular.module(smi2.app.name).controller('LoginController', LoginController);
    LoginController.$inject = [
        '$scope',
        '$state',
        'localStorageService',
        'API',
        '$mdToast',
        'ThemeService',
        '$mdDialog',
        '$cookies'
    ];

    /**
     * @ngdoc controller
     * @name smi2.controller:LoginController
     * @description Login page controller
     */
    function LoginController($scope, $state, localStorageService, API, $mdToast, ThemeService, $mdDialog, $cookies) {

        const ALL_BASES_KEY = 'basesConfig';
        $scope.isChrome = /Chrome/.test(navigator.userAgent);

        $scope.vars = {
            bases: localStorageService.get(ALL_BASES_KEY) || [],
            db: {},
            loading: false,
            version: smi2.app.version,
            themes: ThemeService.list
        };


        $scope.loginCheckDone = () => {
            API.databaseStructure(
                (ds) => {
                    console.log('loginCheckDone ... DS ... done');
                    $state.go('sql');
                }, true);
        };

        /**
         * Login with saving connection settings
         */
        $scope.login = () => {
            $scope.vars.loading = true;
            console.log($scope.vars)
            // 本地测试
            // if (window.location.origin == "http://2.0.0.1:3000") {
            if (window.location.origin == "http://192.168.200.171:3000") {
                // localStorageService.set(CURRENT_BASE_KEY, db);
                let _u = {
                    username: 'clkloguser',
                    password: '123456'
                }
                // $cookies.put('userInfo', JSON.stringify(_u))
                // $cookies.put('userInfo', '{%22username%22:%22clklog%22%2C%22password%22:%22clklog%22}')
                document.cookie = "userInfo=" + JSON.stringify(_u)
                // $cookies.put('Admin-Token', 'Bearer eyJhbGciOiJIUzUxMiJ9.eyJsb2dpbl91c2VyX2tleSI6ImU5MDMzZWE2LWFiYzgtNDM3MC1iNzAwLWY2YzI0YmY5YzA3OSJ9.4eUpFLKKcKhmbCpFEhg-8zy0TaNKs6uKZlb9BCdRdNxX5zqAGXIcTPX-yk7w4oZdjLQQlSOk2kRneikeDze_EA')
                $cookies.put('Admin-Token', 'Bearer eyJhbGciOiJIUzUxMiJ9.eyJsb2dpbl91c2VyX2tleSI6IjgyNjgzZjUzLWFhYTYtNGEyNC05NDEyLTczNmIwMWU5OWQyZCJ9.fWk1qYAD2BnqksH9GMka5vwD_5ndnsyNhVJ2VlFOFp9AAKPEtu4mg5IAnPnINReeg7N9PUIrhZHyQduOAF4vOQ')
            }
            console.log(window.config)
            $scope.vars.db = {
                $$hashKey: "object:16",
                NotCH1_1_54276: true,
                host:'/',
                id: 1723700473888,
                login: $cookies.getObject('userInfo').username,
                name: "clklog",
                password: $cookies.getObject('userInfo').password,
            };
            // Saving to LocalStorage
            if ($scope.vars.db.id) {
                for (var i = 0; i < $scope.vars.bases.length; i++) {
                    if ($scope.vars.bases[i].id == $scope.vars.db.id) {
                        $scope.vars.bases[i] = $scope.vars.db;
                        break;
                    }
                }
            } else {
                $scope.vars.db.id = (new Date()).getTime();
                $scope.vars.bases.push($scope.vars.db);
            }
            localStorageService.set(ALL_BASES_KEY, $scope.vars.bases);

            API.setConnection($scope.vars.db);

            // API.fetchQuery('SELECT \'login success\'').then( data => {

            // $mdToast.show(
            // $mdToast
            //     .simple()
            //     .content('Login OK! Loading ...')
            //     .theme(ThemeService.theme)
            //     .position('bottom right')
            // );
            $scope.loginCheckDone();
            // },(x) => {
            //     $scope.vars.loading = false;
            //     let msg='';
            //     if (x && !angular.isUndefined(x.data))
            //     {
            //         if (x.data)
            //             msg=x.data;
            //     }
            //     if (_.isString(x)) msg=x;
            //     console.error('--------------- ^^^^^^ ERROR ^^^^^^^ ---------------------');
            //     console.log('Error on login',x);
            //     $mdToast.show(
            //         $mdToast
            //             .simple()
            //             .content('Login or connect error, check host:port,login & password '+msg)
            //             .theme(ThemeService.theme)
            //             .position('bottom right')
            //     );
            // });//Login
        };

        /**
         * Help )
         */
        $scope.help = (ev) => {

            function DialogController($scope, $mdDialog) {
                $scope.vars = {
                    version: smi2.app.version,
                    buildDate: smi2.app.buildDate,
                };

                $scope.hide = function () {
                    $mdDialog.hide();
                };

                $scope.cancel = function () {
                    $mdDialog.cancel();
                };

                $scope.answer = function (answer) {
                    $mdDialog.hide(answer);
                };
            }

            $mdDialog.show({
                controller: DialogController,
                templateUrl: 'app/base/helpDialogLogin.html',
                parent: angular.element(document.body),
                targetEvent: ev,
                clickOutsideToClose: true
            });

        };

        /**
         * Remove connection item
         */
        $scope.add = () => {
            let x = angular.copy($scope.vars.db);
            x.id = (new Date()).getTime();

            if (!x.name) {
                x.name = "new connection";
            }
            console.warn(x);
            $scope.vars.bases.push(x);
        };

        $scope.remove = () => {
            const index = $scope.vars.bases.findIndex((item) => (item.id == $scope.vars.db.id));
            console.warn($scope.vars.bases, index);
            $scope.vars.bases.splice(index);
            localStorageService.set(ALL_BASES_KEY, $scope.vars.bases);
            $scope.vars.db = {};
        };

        /**
         * Change UI theme
         * @param theme
         */
        $scope.setUiTheme = (theme) => ThemeService.set(theme.name);
        $scope.login()
    }

})(angular, smi2);
