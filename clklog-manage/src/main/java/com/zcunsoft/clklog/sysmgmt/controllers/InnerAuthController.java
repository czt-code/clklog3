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

package com.zcunsoft.clklog.sysmgmt.controllers;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.zcunsoft.clklog.sysmgmt.cfg.ClickhouseBasicAuthProperties;
import com.zcunsoft.clklog.sysmgmt.models.enums.ErrorCode;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * auth校验管理.
 */
@RestController
@RequestMapping(path = "/inner-auth")
@Tag(name = "auth校验", description = "auth校验")
public class InnerAuthController {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Resource
	private ClickhouseBasicAuthProperties clickhouseBasicAuthProperties;

	@Operation(summary = "内部auth校验")
	@RequestMapping(path = "", method = { RequestMethod.POST, RequestMethod.GET })
	public ResponseBase<Integer> checkAuth(HttpServletRequest request, HttpServletResponse response) {
		logger.info("auth validated for uri:" + request.getHeader("X-Original-URI"));
		response.addHeader("X-clickhouse-basic", "Basic " + clickhouseBasicAuthProperties.getReadOnlyAuth());
		return new ResponseBase<Integer>(ErrorCode.Success, null, 0);
	}

}
