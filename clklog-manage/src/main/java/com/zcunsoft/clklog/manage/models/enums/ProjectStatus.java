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

package com.zcunsoft.clklog.manage.models.enums;


/**
 * 项目状态
 */
public enum ProjectStatus {
    Saved("已保存", 200),
    Disable("已停用", 300),
    Deleted("已删除", 400);

    /** 枚举值. */
    private final int value;

    private final String name;

    /**
     * 初始化.
     *
     * @param value the value
     */

    ProjectStatus(String name, int value) {
        this.name = name;
        this.value = value;
    }

    /**
     * 根据type,返回相应的枚举.
     *
     * @param type 枚举值
     * @return 枚举
     */
    public static ProjectStatus valueOf(int type) {
        for (ProjectStatus codeValue : values()) {
            if (codeValue.value == type) {
                return codeValue;
            }
        }
        throw new IllegalArgumentException(
                String.format("There is no value with type '%s' in Enum %s", type, ProjectStatus.class.getName()));
    }

    /**
     * 获取枚举值.
     *
     * @return 枚举值
     */
    public int getValue() {
        return value;
    }

    public String getName() {
        return name;
    }
}
