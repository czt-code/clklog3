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

package com.zcunsoft.controller;

import com.zcunsoft.models.job.*;
import com.zcunsoft.services.IJobService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping(value = "/job")
public class JobController {
    @Resource
    private IJobService jobService;

    @PostMapping(value = "/add")
    public AddJobResponse addJob(@RequestBody AddJobRequest addJobRequest) {
        return jobService.addJob(addJobRequest);
    }

    @GetMapping(value = "/jobs")
    public GetAllJobResponse getAllJobs() {
        return jobService.getAllJobs();
    }

    @PostMapping(value = "/pause")
    public PauseJobResponse pauseJob(@RequestBody PauseJobRequest pauseJobRequest) {
        return jobService.pauseJob(pauseJobRequest.getJobName(), pauseJobRequest.getJobQueueKey());
    }

    @PostMapping(value = "/resume")
    public ResumeJobResponse resumeJob(@RequestBody ResumeJobRequest resumeJobRequest) {
        return jobService.resumeJob(resumeJobRequest.getJobName(), resumeJobRequest.getJobQueueKey());
    }

    @PostMapping(value = "/reschedule")
    public ReScheduleJobResponse reScheduleJob(@RequestBody ReScheduleJobRequest reScheduleJobRequest) {
        return jobService.reScheduleJob(reScheduleJobRequest.getJobName(), reScheduleJobRequest.getJobQueueKey(), reScheduleJobRequest.getCron());
    }

    @PostMapping(value = "/delete")
    public DeleteJobResponse deleteJob(@RequestBody DeleteJobRequest deleteJobRequest) {
        return jobService.deleteJob(deleteJobRequest.getJobName(), deleteJobRequest.getJobQueueKey());
    }
}
