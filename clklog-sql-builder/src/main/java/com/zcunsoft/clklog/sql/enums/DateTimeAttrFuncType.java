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

package com.zcunsoft.clklog.sql.enums;
/**
 * 时间类属性的函数类型
 */
public enum DateTimeAttrFuncType {
    absolute_between("绝对时间", "absolute_between"),
    extract_between("时段区间", "extract_between"),
    relative_within("相对当前时间点", "relative_within"),
    relative_between("相对当前时间区间", "relative_between"),
    isSet("有值", "isSet"),
    notSet("没值", "notSet");
    /**
     * 枚举值.
     */
    private final String value;

    private final String name;

    /**
     * 初始化.
     *
     * @param value the value
     */

    DateTimeAttrFuncType(String name, String value) {
        this.name = name;
        this.value = value;
    }

    /**
     * 根据name,返回相应的枚举.
     *
     * @param name 枚举值
     * @return 枚举
     */
    public static DateTimeAttrFuncType parse(String name) {
        for (DateTimeAttrFuncType codeValue : values()) {
            if (codeValue.value.equalsIgnoreCase(name) || codeValue.name.equalsIgnoreCase(name)) {
                return codeValue;
            }
        }
        return null;
    }

    public static String getName(String name) {
        DateTimeAttrFuncType libType = parse(name);
        return libType != null ? libType.getName() : name;
    }

    /**
     * 获取枚举值.
     *
     * @return 枚举值
     */
    public String getValue() {
        return value;
    }

    public String getName() {
        return name;
    }
}
