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
 * Copyright (c) 2017. Smi2
 */

angular.module(smi2.app.name)
    .directive('pivot', [function() {
        return {
            restrict: 'AE',
            scope: {
                data: '=',
                config: '=',
                editMode: '='
            },
            link: function(scope, elem, attr) {
                var renderers = $.extend($.pivotUtilities.renderers);

                if (scope.config == null) {
                    scope.config = {
                        rows: [],
                        cols: []
                    };
                }

                scope.renderPivotTable = function() {
                    $(elem).pivot(scope.data, {
                        renderers: renderers,
                        rendererName: "Table",
                        cols: scope.config.cols,
                        rows: scope.config.rows,
                        onRefresh: function(config) {
                            var config_copy = JSON.parse(JSON.stringify(config));
                            //delete some values which are functions
                            delete config_copy["aggregators"];
                            delete config_copy["renderers"];
                            delete config_copy["derivedAttributes"];
                            //delete some bulky default values
                            delete config_copy["rendererOptions"];
                            delete config_copy["localeStrings"];
                            scope.config = config_copy;
                            scope.$apply();
                        }
                    });
                };

                scope.renderPivotUITable = function() {
                    $(elem).pivotUI(scope.data);

                    // , {
                    //     renderers: renderers,
                    //     rendererName: "Table",
                    //     cols: scope.config.cols,
                    //     rows: scope.config.rows,
                    //     onRefresh: function(config) {
                    //         var config_copy = JSON.parse(JSON.stringify(config));
                    //         //delete some values which are functions
                    //         delete config_copy["aggregators"];
                    //         delete config_copy["renderers"];
                    //         delete config_copy["derivedAttributes"];
                    //         //delete some bulky default values
                    //         delete config_copy["rendererOptions"];
                    //         delete config_copy["localeStrings"];
                    //         scope.config = config_copy;
                    //         scope.$apply();
                    //     }
                    // });
                };

                scope.$watch('scope.editMode', function(newValue, oldValue) {
                    console.log("watch" + scope.editMode);
                    if (newValue) {
                        if (scope.editMode) {
                            scope.renderPivotUITable();
                        } else {
                            scope.renderPivotTable();
                        }
                    }
                }, true);
                scope.renderPivotUITable();

                // if (scope.editMode) {

                // } else {
                //     scope.renderPivotTable();
                // }
            }
        };
    }]);
