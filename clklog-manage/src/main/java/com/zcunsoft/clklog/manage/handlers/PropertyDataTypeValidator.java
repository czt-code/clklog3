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

package com.zcunsoft.clklog.manage.handlers;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.List;

/**
 * Property数据类型校验器.
 */
public class PropertyDataTypeValidator implements ConstraintValidator<PropertyDataType, String> {
	private List<String> validPropertyDataTypes;

	@Override
	public void initialize(PropertyDataType propertyDataType) {
		validPropertyDataTypes = Arrays.asList("STRING", "DATETIME", "NUMBER", "BOOL", "LIST");
	}

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		if (value == null) {
			return false;
		}
		return validPropertyDataTypes.contains(value);
	}
}
