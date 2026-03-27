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

    angular.module(smi2.app.name).directive('mousepointMenu', MousepointMenu);

    function MousepointMenu() {
        return {
            restrict: 'A',
            require: 'mdMenu',
            link: function($scope, $element, $attrs, RightClickContextMenu){
                $scope.$mdOpenMousepointMenu = function($event){
                    const offset = angular.element($event.currentTarget).offset();
                    RightClickContextMenu.offsets = function(){
                        return {
                            left: $event.pageX - offset.left,
                            top: $event.pageY - offset.top + 8
                        };
                    };
                    RightClickContextMenu.open($event);
                };
            }
        };
    }
})(angular, smi2);
