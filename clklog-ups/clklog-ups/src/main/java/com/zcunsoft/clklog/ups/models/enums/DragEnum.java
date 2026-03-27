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

/**
 *
 */
package com.zcunsoft.clklog.ups.models.enums;


public enum DragEnum {
    INNER("为其子节点", "inner"),
    AFTER("插入其后", "after"),
    BEFORE("插入其前", "before");

    /** 枚举值. */
    private final String value;

    private final String name;

    /**
     * 初始化.
     *
     * @param value the value
     */

    DragEnum(String name, String value) {
        this.name = name;
        this.value = value;
    }

    /**
     * 根据type,返回相应的枚举.
     *
     * @param type 枚举值
     * @return 枚举
     */
    public static DragEnum valueOf(Integer type) {
        for (DragEnum codeValue : values()) {
            if (codeValue.value.equals(type)) {
                return codeValue;
            }
        }
        throw new IllegalArgumentException(
                String.format("There is no value with type '%s' in Enum %s", type, DragEnum.class.getName()));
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
