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

package com.zcunsoft.clklog.api.models.visituri.enums;



import org.apache.commons.lang3.StringUtils;


public enum SelectOption {
	All("All", "所有"),
	Entry("Entry", "入口页查询"),
	Exit("Exit", "退出页查询");
    private String code;
    private String name;

    private SelectOption(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static SelectOption fromCode(String code) {
        if (StringUtils.isEmpty(code)) {
            return SelectOption.All;
        }
        for (SelectOption value : SelectOption.values()) {
            if (value.isEqual(code)) {
                return value;
            }
        }
        return SelectOption.All;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

   

    public boolean isEqual(String code) {
        return StringUtils.isNotEmpty(code) ? this.code.equalsIgnoreCase(code) : false;
    }

}
