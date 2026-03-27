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

package com.zcunsoft.clklog.api.handlers;

import com.zcunsoft.clklog.common.exception.ServiceException;

import com.zcunsoft.clklog.common.model.ResponseBase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.NotReadablePropertyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolationException;

/**
 * 公共异常处理
 */
@RestControllerAdvice
@Slf4j
public class CommonExceptionHandler {

	@SuppressWarnings("rawtypes")
	@ExceptionHandler({ MethodArgumentNotValidException.class })
	@ResponseStatus(HttpStatus.OK)
	@ResponseBody
	public ResponseBase handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
		BindingResult bindingResult = ex.getBindingResult();
		StringBuilder sb = new StringBuilder("校验失败:");
		for (FieldError fieldError : bindingResult.getFieldErrors()) {
			sb.append(fieldError.getField()).append("：").append(fieldError.getDefaultMessage()).append(", ");
		}
		String msg = sb.toString();
		return ResponseBase.fail(101, msg);
	}

	@SuppressWarnings("rawtypes")
	@ExceptionHandler({ ConstraintViolationException.class })
	@ResponseStatus(HttpStatus.OK)
	@ResponseBody
	public ResponseBase handleConstraintViolationException(ConstraintViolationException ex) {
		return ResponseBase.fail(101, ex.getMessage());
	}

	@SuppressWarnings("rawtypes")
	@ExceptionHandler({ NotReadablePropertyException.class })
	@ResponseStatus(HttpStatus.OK)
	@ResponseBody
	public ResponseBase handleNotReadablePropertyException(NotReadablePropertyException ex) {
		return ResponseBase.fail(101, ex.getMessage());
	}

	@SuppressWarnings("rawtypes")
	@ExceptionHandler({ HttpMessageNotReadableException.class })
	@ResponseStatus(HttpStatus.OK)
	@ResponseBody
	public ResponseBase handleJsonNotReadablePropertyException(HttpMessageNotReadableException ex) {
		return ResponseBase.fail(101, ex.getMessage());
	}

	@SuppressWarnings("rawtypes")
	@ExceptionHandler({ ServiceException.class })
	@ResponseStatus(HttpStatus.OK)
	@ResponseBody
	public ResponseBase handleServiceException(ServiceException ex) {
		log.error("业务异常", ex);
		return ResponseBase.fail(ex.getCode(), ex.getMessage());
	}

	@SuppressWarnings("rawtypes")
	@ExceptionHandler({ Exception.class })
	@ResponseStatus(HttpStatus.OK)
	@ResponseBody
	public ResponseBase handleException(Exception ex) {
		log.error("未知系统错误", ex);
		return ResponseBase.fail(500, ex.getMessage());
	}
}
