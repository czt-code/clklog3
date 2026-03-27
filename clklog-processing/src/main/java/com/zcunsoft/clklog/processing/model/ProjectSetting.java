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

package com.zcunsoft.clklog.processing.model;

import lombok.Data;

import java.util.List;

/**
 * 项目配置.
 */
@Data
public class ProjectSetting {
    /**
     * 排除的IP地址.
     */
    private String excludedIp;

    /**
     * 排除的用户代理列表.
     */
    private String excludedUa;

    /**
     * 排除的URL参数列表.
     */
    private String excludedUrlParams;

    /**
     * 站内搜索关键词参数.
     */
    private String searchwordKey;

    /**
     * 站内搜索关键词参数分类.
     */
    private String searchwordCategoryKey;

    /**
     * url路径清洗规则.
     */
    private String uriPathRules;

    /**
     * url路径清洗规则列表.
     */
    private List<PathRule> pathRuleList;

    /**
     * 数据时效范围(单位秒)
     */
    private List<Long> dataValidTimeScope;

    /**
     * sdk lib列表.
     */
    private List<String> sdkLibList;
}
