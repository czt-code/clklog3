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

import {
    attr_string,
    attr_number,
    attr_boolean,
    attr_dateTime,
    attr_list
} from "@/utils/options";

// 类型与options的映射
const typeOptionsMap = {
    STRING: attr_string,
    NUMBER: attr_number,
    DATETIME: attr_dateTime,
    BOOL: attr_boolean,
    LIST: attr_list,
};

// 通用获取方法
export function getOptionsByType(type) {
    if (!type) return [];
    return typeOptionsMap[type] || [];
} 