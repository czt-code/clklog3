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

package com.zcunsoft.clklog.processing.cfg;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * 接收服务配置.
 */
@ConfigurationProperties("clklog-processing")
@Data
public class ProcessingSetting {

    /**
     * 日志处理线程数.
     */
    private int threadCount = 2;


    /**
     * 第三方资源路径.
     */
    private String resourcePath = "";

    /**
     * 数据时效范围(单位秒).
     */
    private List<Long> dataValidTimeScope = new ArrayList<>(Arrays.asList(2592000L, -172800L));

    /**
     * 是否插入分析表.
     */
    private boolean insertAnalysisTableEnable = true;

    /**
     * sdk lib列表.
     */
    private List<String> sdkLibs;
}
