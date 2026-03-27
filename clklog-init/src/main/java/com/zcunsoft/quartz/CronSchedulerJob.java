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


import com.zcunsoft.cfg.InitSetting;
import com.zcunsoft.services.IJobService;
import org.quartz.*;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


/**
 * job计划.
 */
@Component
public class CronSchedulerJob {

    @Resource
    private SchedulerFactoryBean schedulerFactoryBean;

    @Resource
    private InitSetting setting;


    @Resource
    private IJobService jobService;


    /**
     * Schedule jobs.
     *
     * @throws SchedulerException the scheduler exception
     */
    public void scheduleJobs() throws SchedulerException {
        Scheduler scheduler = schedulerFactoryBean.getScheduler();

        String jobName = "quartz_scripts_job";
        String jobGroup = "quartz_scripts_group";

        if (jobService.isJobExist(JobKey.jobKey(jobName, jobGroup)) != -1) {
            jobService.reScheduleJob(jobName, jobGroup, setting.getQuartzScriptsCron());
        } else {
            JobDetail jobDetail = JobBuilder.newJob(CalcScriptsJob.class)
                    .withIdentity(jobName, jobGroup)
                    .build();
            CronScheduleBuilder scheduleBuilder = CronScheduleBuilder
                    .cronSchedule(setting.getQuartzScriptsCron()).withMisfireHandlingInstructionDoNothing();
            CronTrigger cronTrigger = TriggerBuilder.newTrigger().withIdentity(jobName, jobGroup)
                    .withSchedule(scheduleBuilder).build();
            scheduler.scheduleJob(jobDetail, cronTrigger);
        }
    }
}
