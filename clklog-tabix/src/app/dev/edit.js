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

    angular.module(smi2.app.name).controller('EditController', EditController);
    EditController.$inject = [
        '$scope',
        'API',
        'ThemeService',
        '$interval',
        'localStorageService',
        '$mdDialog',
        '$window',
        'hotRegisterer'
    ];


    function EditController($scope, API, ThemeService, $interval, localStorageService,$mdDialog,$window,hotRegisterer) {

        $scope.vars = {
            loading:false,
            show:false,
            counter:10,
        };
        $scope.aceLoaded = (editor) => {
            console.log("aceLoaded : ACE editor init on creation");
            editor.$blockScrolling = Infinity;
            editor.setOptions({
                fontSize: '14px',
                enableBasicAutocompletion : true,
                behavioursEnabled:true ,
                wrapBehavioursEnabled:true ,
                highlightSelectedWord:true ,
                showInvisibles:true ,
                showGutter:true ,
                useWrapMode : true,
                enableLiveAutocompletion:true,
                liveAutocompletionDelay: 500,
                liveAutocompletionThreshold: 1
            });
            editor.setTheme('ace/theme/cobalt');

            editor.clearSelection();
            editor.focus();
            editor.selection.moveTo(0, 0);


            editor.session.setMode({
                path: "ace/mode/clickhouse",
                v: Date.now()
            });
            editor.session.bgTokenizer.start(0);

            editor.session.setValue("SELECT * FROM sin(),cos()");

        }

    }
})(angular, smi2);
