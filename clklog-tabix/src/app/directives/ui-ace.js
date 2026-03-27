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

'use strict';
/**
 * Binds a ACE Editor widget
 */
angular.module('ui.ace', [])
  .constant('uiAceConfig', {})
  .directive('uiAce', ['uiAceConfig', function (uiAceConfig) {
    if (angular.isUndefined(window.ace)) {
      throw new Error('ui-ace need ace to work... (o rly?)');
    }
    return {
      restrict: 'EA',
      scope:{
            onChange:'=?',
            load:'=?'
      },
      link: function (scope, elm, attrs) {

        /**
         * ACE editor
         * @type object
         */
        let acee = window.ace.edit(elm[0]);

        console.time("Ace Load");


        scope.load(acee);



        if (scope.onChange) {
            console.warn("Ace+bind:scope.onChange");
            acee.session.on('change', function (e) {
                scope.onChange(acee.session);
            });
        }

        // console.groupEnd("Ace Load");
        console.timeEnd("Ace Load");

        elm.on('$destroy', function () {
          acee.session.$stopWorker();
          acee.destroy();
        });
        // low speed watch
        scope.$watch(function() {
          return [elm[0].offsetWidth, elm[0].offsetHeight];
        }, function() {
          acee.resize();
          acee.renderer.updateFull();
        }, true);

      }
    };
  }]);
