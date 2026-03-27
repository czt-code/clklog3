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

package com.zcunsoft.clklog.ups.handler;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.zcunsoft.clklog.common.exception.ServiceException;

/**
 * 全局异常处理
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
	protected final Logger logger = LoggerFactory.getLogger(this.getClass());

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public R<?> exceptionHandler(MethodArgumentNotValidException e) {
		return R.fail(HttpStatus.BAD_REQUEST.value(), e.getBindingResult().getFieldError().getDefaultMessage());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public R<?> exceptionHandler(IllegalArgumentException e) {
		return R.fail(HttpStatus.BAD_REQUEST.value(), e.getMessage());
	}

	@ExceptionHandler(ServiceException.class)
	public R<?> handleServiceException(ServiceException e, HttpServletRequest request) {
		logger.info("{}:{}", request.getRequestURI(), e.getMessage());
		return R.fail(e.getCode().intValue(), e.getMessage());
	}

	@ExceptionHandler(RuntimeException.class)
	public R<?> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
		logger.error(e.getMessage(), e);
		logger.info("路径：{}", request.getRequestURI());
		return R.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), e.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public R<?> handleException(Exception e, HttpServletRequest request) {
		logger.error(e.getMessage(), e);
		logger.info("路径：{}", request.getRequestURI());
		return R.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统异常，请联系管理员");
	}
}
