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

package com.zcunsoft.models;

import lombok.Data;
import org.quartz.JobDataMap;

import java.io.Serializable;

@Data
public class JobInfo implements Serializable {
    private static final long serialVersionUID = 8026140551673459050L;
    private String id;
    private String jobName;
    private String jobGroup;
    private String jobClassName;
    private String triggerName;
    private String triggerGroup;
    private String cron;
    private String description;
    private String preFiretime;
    private String nextFiretime;
    private String state;
    private JobDataMap jobDataMap;
}
