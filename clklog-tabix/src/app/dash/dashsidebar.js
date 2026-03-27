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

(( angular, smi2 ) => {
    'use strict';

    angular.module( smi2.app.name ).controller( 'DashSidebarController', DashSidebarController );
    DashSidebarController.$inject = [
        '$scope',
        '$rootScope',
        '$state',
        'API',
        'ThemeService',
        '$mdSidenav', '$mdToast','$mdDialog', '$timeout','localStorageService'

    ];

    /**
     * @ngdoc controller
     * @name smi2.controller:DashSidebarController
     * @description Контроллер бокового меню
     */
    function DashSidebarController($scope, $rootScope, $state, API, ThemeService, $mdSidenav, $mdToast,$mdDialog, $timeout,localStorageService) {

        $scope.vars = {
            loaded: false,
            error: false,
            tree: [ ]
        };

        $scope.vars.scrollConfig = {
            autoHideScrollbar: false,
            theme: ThemeService.isDark( )
                ? 'light'
                : 'dark',
            scrollButtons: {
                enable: false
            },
            scrollInertia: 400,
            advanced: {
                updateOnContentResize: true
            }
        };
        $scope.vars.metis = {
            config: {
                toggle: false,
                preventDefault: false
            }
        };

        $scope.openDash = (id) =>   {
                console.log("openDash",id);
                $state.go('dashId',{dashId:id});
        };

        $scope.reLoad = () =>   {


            $scope.vars.loaded = false;
            $scope.vars.error = false;
            $scope.vars.tree = [];

            return false;

            // API.getDashboardsTree().then(
            // (data)=> {
            //     $scope.vars.tree=data.tree;
            //     $scope.vars.items=data.list;
            //     $scope.vars.loaded=true;
            //     $scope.vars.error=false;
            //     console.info("tree",data);
            //     $timeout(function () {
            //         // console.info("SideBar - loaded,run metisMenu - apply");
            //         $scope.vars.loaded = true;
            //         $scope.vars.error = false;
            //         // console.time("metisMenu");
            //         $('#sideBarMetismenu').metisMenu();
            //
            //         // console.timeEnd("metisMenu");
            //     }, 100);
            //
            // },(respond)=>{
            //     $scope.showAlertDatabaseStructure(respond);
            // });
        };

        $scope.reLoad();
    }
})( angular, smi2 );
