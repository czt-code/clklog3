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

package com.zcunsoft.services;

import com.zcunsoft.models.job.*;
import org.quartz.JobKey;


public interface IJobService {

    /**
     * 查询所有Job
     *
     * @return Job列表的响应
     */
    GetAllJobResponse getAllJobs();

    /**
     * 恢复Job
     *
     * @param jobName  Job名称
     * @param jobGroup Job分组名
     * @return 是否恢复Job成功
     */
    ResumeJobResponse resumeJob(String jobName, String jobGroup);

    /**
     * 停止Job
     *
     * @param jobName  Job名称
     * @param jobGroup Job分组名
     * @return 是否停止Job成功
     */
    PauseJobResponse pauseJob(String jobName, String jobGroup);

    /**
     * 修改Job执行周期
     *
     * @param jobName        Job名称
     * @param jobGroup       Job分组名
     * @param cronExpression cron执行周期
     * @return 是否成功修改Job执行周期
     */
    ReScheduleJobResponse reScheduleJob(String jobName, String jobGroup, String cronExpression);

    /**
     * 删除Job
     *
     * @param jobName  Job名称
     * @param jobGroup Job分组名
     * @return 是否删除Job成功
     */
    DeleteJobResponse deleteJob(String jobName, String jobGroup);

    /**
     * 新增Job
     *
     * @param addJobRequest Job信息
     * @return 是否新增Job成功
     */
    AddJobResponse addJob(AddJobRequest addJobRequest);

    /**
     * 判断Job是否存在
     *
     * @param jobKey Job编号
     * @return 是否存在Job
     */
    int isJobExist(JobKey jobKey);

    /**
     * 通知 执行任务
     *
     * @param jobId       任务Id
     * @param jobQueueKey Job队列名
     */
    void notifyJobToExecute(String jobId, String jobQueueKey);
}
