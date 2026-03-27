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

import com.zcunsoft.clklog.api.services.utils.FilterBuildUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 渠道校验器
 */
public class ChannelValidator implements ConstraintValidator<IChannel, List<String>> {

    @Override
    public boolean isValid(List<String> valueList, ConstraintValidatorContext context) {
        boolean valid = true;
        if (valueList != null) {
            LinkedHashMap<String, String> linkedHashMap = FilterBuildUtils.getLibTypeMap();
            for (String value : valueList) {
                boolean singleValid = false;
                if (value != null) {
                    if (value.trim().isEmpty()) {
                        singleValid = true;
                    } else {
                        for (Map.Entry<String, String> item : linkedHashMap.entrySet()) {
                            if (item.getValue().split(",")[1].equals(value)) {
                                singleValid = true;
                                break;
                            }
                        }
                    }
                }
                valid = singleValid;
                if (!singleValid) {
                    break;
                }
            }
        }
        return valid;
    }
}
