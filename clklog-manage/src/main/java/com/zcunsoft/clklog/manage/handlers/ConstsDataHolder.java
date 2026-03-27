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

package com.zcunsoft.clklog.manage.handlers;

import com.zcunsoft.clklog.manage.models.ck.LogEventPropertyOper;
import lombok.Data;

import java.sql.Timestamp;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * 本地缓存.
 */
@Data
public class ConstsDataHolder {

    /**
     * 全局项目编码
     */
    private final String globalProjectCode = "clklog-global";

    /**
     * 系统开始日期
     */
    private volatile Timestamp startStatDate;

//    /**
//     * 事件操作的阻塞队列
//     */
//    private final BlockingQueue<LogEventPropertyOper> eventQueue = new LinkedBlockingQueue<>();

    /**
     * 事件操作的延迟队列
     */
    @Deprecated
    private final DelayQueue<LogEventPropertyOper> delayQueue = new DelayQueue<>();

}
