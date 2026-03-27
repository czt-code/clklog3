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

(function(){
    var module = angular.module('angular-pivottable', []);

    module.directive('ngPivot', function(){
        return {
            restrict: 'A',
            link: function(scope, element, attrs) {

                // Build Pivot
                var render = function(data, config){
                    if(data !== undefined){
                        element.pivotUI(data);
                    }else{
                        throw "Invalid data input on angular-pivot directive :) -"
                    }
                }

                //Attempt to load google charts
                if(typeof google != 'undefined') {
                    google.load('visualization', '1.0', {
                        packages: ['corechart','charteditor'],
                        callback: function() {

                            var derivers = $.pivotUtilities.derivers;
                            var renderers = $.extend($.pivotUtilities.renderers, $.pivotUtilities.gchart_renderers);
                            var config = {
                                renderers : renderers
                            };
                            // First render
                            render(scope.$eval(attrs.ngPivot), config);
                        }
                    });
                }else{
                    // First render
                    render(scope.$eval(attrs.ngPivot), config);
                    var config = {};
                }

                // Data binding
                scope.$watch(attrs.ngPivot, function(value){
                    // Reload pivot
                    render(value, config);
                })

            }
        }
    })
})();