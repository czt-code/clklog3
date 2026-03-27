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

package com.zcunsoft.clklog.sysmgmt.services;

import com.zcunsoft.clklog.sysmgmt.models.enums.ErrorCode;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * 错误码的说明服务
 */
@Service
public class CodeServiceImpl implements ICodeService {

	private final MessageSource codeMessageSource;

	private final String messagePrefix = "code";
	private final Object[] emptyArgs = new Object[0];

	public CodeServiceImpl(MessageSource codeMessageSource) {
		this.codeMessageSource = codeMessageSource;
	}

	@Override
	public String getMessage(ErrorCode code, Object[] args) {
		String fullCode = String.format("%s.%s", messagePrefix, code.toString());
		Locale locale = LocaleContextHolder.getLocale();

		String message = codeMessageSource.getMessage(fullCode, args, locale);

		return message;
	}

	@Override
	public String getMessage(ErrorCode code) {
		return getMessage(code, emptyArgs);
	}
}
