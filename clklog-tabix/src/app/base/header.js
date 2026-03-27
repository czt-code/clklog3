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

	angular.module(smi2.app.name).controller('HeaderController', HeaderController);
	HeaderController.$inject = ['$scope', '$state', 'API', 'ThemeService','$mdDialog'];

	/**
	 * @ngdoc controller
	 * @name smi2.controller:HeaderController
	 * @description Controller for layout header
	 */
	function HeaderController($scope, $state, API, ThemeService,$mdDialog) {
        $scope.appPath = window.config.appPath
		$scope.user = API.getConnectionInfo().name;
        $scope.themes = ThemeService.list;
        $scope.isTabixServer=API.isTabixServer();

        $scope.isChrome=/Chrome/.test(navigator.userAgent);
        $scope.vars = {
            disable_exit: window.global_tabix_disable_exit,
            hideExitButton:!window.global_tabix_disable_exit
        };


		/**
		 * Logout )
		 */
		$scope.help = (ev) => {

            function DialogController($scope, $mdDialog) {
                $scope.vars = {
                    version: smi2.app.version,
                    buildDate: smi2.app.buildDate,
                };

                $scope.hide = function() {
                    $mdDialog.hide();
                };

                $scope.cancel = function() {
                    $mdDialog.cancel();
                };

                $scope.answer = function(answer) {
                    $mdDialog.hide(answer);
                };
            }

            $mdDialog.show({
                controller: DialogController,
                templateUrl: 'app/base/helpDialogRu.html',
                parent: angular.element(document.body),
                targetEvent: ev,
                clickOutsideToClose:true
            });

        };
		$scope.logout = () => {
			API.clear();
			$state.go('login');
            // 关闭当前页面
		};

        /**
         * Change UI theme
         * @param theme
         */
        $scope.setUiTheme = (theme) => {
            ThemeService.set(theme.name);
            window.location.reload();
        }
	}
})(angular, smi2);
