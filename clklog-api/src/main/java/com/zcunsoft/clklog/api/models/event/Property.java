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

package com.zcunsoft.clklog.api.models.event;

import lombok.Data;

import java.util.HashMap;
import java.util.List;

/**
 * 属性.
 */
@Data
public class Property {
    /**
     * 属性名.
     */
    private String name;
    /**
     * 属性值类型.
     */
    private String dataType;

    /**
     * 格式定义.
     */
    private List<String> sourceFmtList;

    /**
     * 所属事件.
     */
    private HashMap<String, String> eventMap;

    /**
     * 是否公共.
     */
    private boolean isCommon;


}
