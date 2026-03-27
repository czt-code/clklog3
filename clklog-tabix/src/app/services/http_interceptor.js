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

	angular.module(smi2.app.name).service('HttpInterceptor', HttpInterceptor);
	HttpInterceptor.$inject = ['$q', '$injector'];

	/**
	 * @ngdoc service
	 * @name smi2.service:HttpInterceptor
	 * @description
	 * Service from handle HTTP requests
	 */
	function HttpInterceptor($q, $injector) {
		return {
			/**
			 * @ngdoc
			 * @name responseError
			 * @description Handle HTTP errors
			 * @param {mixed} rejection
			 * @methodOf smi2.service:HttpInterceptor
			 * @return {promise} $q promise
			 */
			responseError: (rejection) => {

				// If not authorized -> go to login page
				if (rejection.status == 401) {
					$injector.get('$state').go('login');
				}
				return $q.reject(rejection);
			}
		};
	}
})(angular, smi2);
