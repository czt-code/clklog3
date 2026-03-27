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

import com.zcunsoft.clklog.api.models.eventanalysis.enums.DimensionType;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.List;

/**
 * 时间统计维度校验器
 */
public class DimensionTypeValidator implements ConstraintValidator<IDimensionType, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (StringUtils.isBlank(value)) {
            return true;
        }

        boolean valid = false;
        List<DimensionType> dimensionTypeList = EnumUtils.getEnumList(DimensionType.class);
        for (DimensionType dimensionType : dimensionTypeList) {
            if (dimensionType.getValue().equalsIgnoreCase(value)) {
                valid = true;
                break;
            }
        }
        return valid;
    }
}
