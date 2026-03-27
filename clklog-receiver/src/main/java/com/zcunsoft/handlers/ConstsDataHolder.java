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

package com.zcunsoft.handlers;

import com.zcunsoft.model.ProjectSetting;
import com.zcunsoft.model.RawMessage;
import lombok.Data;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.LinkedBlockingQueue;


/**
 * 本地缓存.
 */
@Data
public class ConstsDataHolder {

    /**
     * 项目的全局编码.
     */
    private final String globalAppCode = "clklog-global";

    /**
     * 日志队列
     */
    private final BlockingQueue<RawMessage> logQueue = new LinkedBlockingQueue<>();

    /**
     * 项目配置hash表.
     */
    private final ConcurrentMap<String, ProjectSetting> htProjectSetting = new ConcurrentHashMap<String, ProjectSetting>();

    /**
     * kafka监控状态.
     */
    private volatile boolean isKafkaHealth = true;

}
