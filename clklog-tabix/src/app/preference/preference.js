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
 * Copyright (C) 2017 IgorStrykhar in SMI2
 * All rights reserved.
 */

((angular, smi2,  $) => {
    'use strict';
    angular.module(smi2.app.name).controller('PreferenceController', PreferenceController);
    PreferenceController.$inject = [
        '$scope',
        'Preference', '$state'
    ];

    function PreferenceController($scope, Preference,$state) {

        $scope.vars={
            AceThemes:Preference.getEditorThemes(),
            Themes:Preference.getThemes()
        };

        $scope.state=Preference.getCurrentState();


        // ------- functions -------
        $scope.apply=()=>{
            Preference.apply($scope.state);
            $scope.state=Preference.getCurrentState();
            $state.go('sql');
        };
        $scope.reloadCache=()=>{

        };


    }
})(angular, smi2, window.$);
