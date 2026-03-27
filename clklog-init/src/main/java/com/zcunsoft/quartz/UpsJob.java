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

package com.zcunsoft.quartz;

import com.zcunsoft.handlers.ConstsDataHolder;
import com.zcunsoft.services.IJobService;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;

import javax.annotation.Resource;

/**
 * UPSJob.
 */
public class UpsJob extends QuartzJobBean {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private IJobService jobService;

    /**
     * 缓存实例.
     */
    @Resource
    private ConstsDataHolder constsDataHolder;


    @Override
    protected void executeInternal(JobExecutionContext context) {
        if (constsDataHolder.isDbInited()) {
            JobDataMap map = context.getJobDetail().getJobDataMap();
            String jobId = map.getString("jobId");
            String jobQueueKey = map.getString("jobQueueKey");
            jobService.notifyJobToExecute(jobId, jobQueueKey);
        }
    }
}
