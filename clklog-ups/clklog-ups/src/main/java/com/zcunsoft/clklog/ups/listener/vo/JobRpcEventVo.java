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

package com.zcunsoft.clklog.ups.listener.vo;

import org.springframework.context.ApplicationEvent;

public class JobRpcEventVo extends ApplicationEvent {

    /**
     * @see JobRpcEventType
     */
    private JobRpcEventType type;
    private String jobId;
    private String jobName;
    private String jobQueue;
    private String jobCron;

    public JobRpcEventVo(Object source) {
        super(source);
    }

    public JobRpcEventVo(Object source, String jobId, String jobName, String jobQueue, String jobCron, JobRpcEventType type) {
        super(source);
        this.jobId = jobId;
        this.jobName = jobName;
        this.jobQueue = jobQueue;
        this.jobCron = jobCron;
        this.type = type;
    }

    public JobRpcEventType getType() {
        return type;
    }

    public void setType(JobRpcEventType type) {
        this.type = type;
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

    public String getJobQueue() {
        return jobQueue;
    }

    public void setJobQueue(String jobQueue) {
        this.jobQueue = jobQueue;
    }

    public String getJobCron() {
        return jobCron;
    }

    public void setJobCron(String jobCron) {
        this.jobCron = jobCron;
    }
}
