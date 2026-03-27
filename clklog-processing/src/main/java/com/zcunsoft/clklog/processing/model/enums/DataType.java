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

package com.zcunsoft.clklog.processing.model.enums;


/**
 * 属性类型枚举.
 */
public enum DataType {
    /**
     * String.
     */
    String("String"),
    /**
     * Number.
     */
    Number("Number"),
    /**
     * DateTime.
     */
    DateTime("DateTime"),
    /**
     * List.
     */
    List("List"),
    /**
     * Bool.
     */
    Bool("Bool");

    /**
     * The Name.
     */
    private final String name;

    /**
     * Instantiates a new Data type.
     *
     * @param name the name
     */
    DataType(String name) {
        this.name = name;
    }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }
}
