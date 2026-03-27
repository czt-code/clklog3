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

package com.zcunsoft.clklog.ups.rpc.common;

public class JobRpcRequest {
    private String jobId;
    private String jobName;
    private String jobQueueKey;
    private String cron;

    public JobRpcRequest() {
    }

    public JobRpcRequest(String jobId, String jobName, String jobQueueKey, String cron) {
        this.jobId = jobId;
        this.jobName = jobName;
        this.jobQueueKey = jobQueueKey;
        this.cron = cron;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getJobQueueKey() {
        return jobQueueKey;
    }

    public void setJobQueueKey(String jobQueueKey) {
        this.jobQueueKey = jobQueueKey;
    }

    public String getCron() {
        return cron;
    }

    public void setCron(String cron) {
        this.cron = cron;
    }

    @Override
    public String toString() {
        return "{" +
                "\"jobId\":\"" + jobId + '\"' +
                ",\"jobName\":\"" + jobName + '\"' +
                ",\"jobQueueKey\":\"" + jobQueueKey + '\"' +
                ",\"cron\":\"" + cron + '\"' +
                '}';
    }
}

