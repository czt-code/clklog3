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
 * 用户属性操作类型枚举类.
 */
public enum ProfileType {
    /**
     * 记录用户属性.
     */
    profile_set("profile_set"),
    /**
     * 记录初次设定的属性.
     */
    profile_set_once("profile_set_once"),
    /**
     * 属性值进行累加.
     */
    profile_increment("profile_increment"),
    /**
     * 删除用户.
     */
    profile_delete("profile_delete"),
    /**
     * 给属性追加属性值.
     */
    profile_append("profile_append"),
    /**
     * 删除属性.
     */
    profile_unset("profile_unset");

    /**
     * The Name.
     */
    private final String name;

    /**
     * Instantiates a new Profile type.
     *
     * @param name the name
     */
    ProfileType(String name) {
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
