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

import com.zcunsoft.models.JobInfo;
import com.zcunsoft.models.enums.ErrorCode;
import com.zcunsoft.models.enums.JobQueueType;
import com.zcunsoft.models.job.*;
import com.zcunsoft.quartz.UpsJob;
import org.quartz.*;
import org.quartz.impl.matchers.GroupMatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class JobServiceImp implements IJobService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ThreadLocal<DateFormat> ymdhmsFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    @Resource
    private Scheduler scheduler;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public int isJobExist(JobKey jobKey) {
        int result = 1;
        try {
            JobDetail jobDetail = scheduler.getJobDetail(jobKey);
            List<? extends Trigger> triggers = scheduler.getTriggersOfJob(jobKey);
            if (jobDetail != null) {
                result = triggers.isEmpty() ? 0 : 1;
            } else {
                result = -1;
            }
        } catch (SchedulerException e) {
            result = -1;
            logger.info(jobKey.getName() + " Job不存在！");
        }

        return result;
    }

    @Override
    public GetAllJobResponse getAllJobs() {
        String err = "";
        List<JobInfo> jobInfos = new ArrayList<>();
        try {
            List<String> groups = scheduler.getJobGroupNames();
            int i = 0;
            for (String group : groups) {
                GroupMatcher<JobKey> groupMatcher = GroupMatcher.groupEquals(group);
                Set<JobKey> jobKeys = scheduler.getJobKeys(groupMatcher);
                for (JobKey jobKey : jobKeys) {
                    JobInfo jobInfo = new JobInfo();
                    JobDetail jobDetail = scheduler.getJobDetail(jobKey);
                    jobInfo.setJobName(jobKey.getName());
                    jobInfo.setJobGroup(jobKey.getGroup());
                    jobInfo.setJobClassName(jobDetail.getJobClass().getName());
                    Trigger jobTrigger = scheduler.getTrigger(TriggerKey.triggerKey(jobKey.getName(), jobKey.getGroup()));
                    if (jobTrigger != null) {
                        Trigger.TriggerState tState = scheduler.getTriggerState(TriggerKey.triggerKey(jobKey.getName(), jobKey.getGroup()));
                        jobInfo.setTriggerName(jobKey.getName());
                        jobInfo.setTriggerGroup(jobKey.getGroup());
                        try {
                            CronTrigger cronTrigger = (CronTrigger) jobTrigger;
                            jobInfo.setCron(cronTrigger.getCronExpression());
                        } catch (Exception e) {
                            err = "不是CronTrigger";
                        }
                        if (jobTrigger.getNextFireTime() != null)
                            jobInfo.setNextFiretime(ymdhmsFORMAT.get().format(jobTrigger.getNextFireTime()));
                        jobInfo.setDescription(jobDetail.getDescription());
                        jobInfo.setState(tState.name());
                        jobInfo.setId(UUID.randomUUID().toString());
                        jobInfos.add(jobInfo);
                        i += 1;
                    } else {
                        jobInfo.setState("OVER");
                        jobInfo.setId(UUID.randomUUID().toString());
                        jobInfos.add(jobInfo);
                        i += 1;
                    }
                }
            }
        } catch (SchedulerException e) {
            logger.error("getAllJobs error ", e);
            err = e.getMessage();
        }

        GetAllJobResponse response = new GetAllJobResponse();
        response.setMsg(err);
        response.setCode(err.isEmpty() ? ErrorCode.Success.getValue() : ErrorCode.Failed.getValue());
        response.setData(jobInfos);
        return response;
    }

    @Override
    public ResumeJobResponse resumeJob(String jobName, String jobGroup) {
        String err = "";
        boolean result = true;
        try {
            scheduler.resumeJob(JobKey.jobKey(jobName, jobGroup));
        } catch (SchedulerException e) {
            result = false;
            logger.error("resumeJob error ", e);
            err = e.getMessage();
        }
        ResumeJobResponse response = new ResumeJobResponse();
        response.setMsg(err);
        response.setCode(err.isEmpty() ? ErrorCode.Success.getValue() : ErrorCode.Failed.getValue());
        response.setData(result);
        return response;
    }

    @Override
    public PauseJobResponse pauseJob(String jobName, String jobGroup) {
        String err = "";
        boolean result = true;
        try {
            scheduler.pauseJob(JobKey.jobKey(jobName, jobGroup));
        } catch (SchedulerException e) {
            result = false;
            logger.error("pauseJob error ", e);
            err = e.getMessage();
        }

        PauseJobResponse response = new PauseJobResponse();
        response.setMsg(err);
        response.setCode(err.isEmpty() ? ErrorCode.Success.getValue() : ErrorCode.Failed.getValue());
        response.setData(result);
        return response;
    }

    @Override
    public ReScheduleJobResponse reScheduleJob(String jobName, String jobGroup, String cronExpression) {
        String err = "";
        boolean result = true;
        try {
            Trigger.TriggerState triggerState = scheduler.getTriggerState(TriggerKey.triggerKey(jobName, jobGroup));
            CronTrigger cronTriggerOld = (CronTrigger) scheduler.getTrigger(TriggerKey.triggerKey(jobName, jobGroup));
            if (!cronTriggerOld.getCronExpression().equals(cronExpression)) {
                CronTrigger cronTriggerNew = TriggerBuilder.newTrigger().withIdentity(jobName, jobGroup)
                        .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression))
                        .build();
                scheduler.rescheduleJob(TriggerKey.triggerKey(jobName, jobGroup), cronTriggerNew);
                if (triggerState.name().equals("PAUSED"))
                    this.pauseJob(jobName, jobGroup);
            }
        } catch (SchedulerException e) {
            result = false;
            logger.error("reScheduleJob error ", e);
            err = e.getMessage();
        }

        ReScheduleJobResponse response = new ReScheduleJobResponse();
        response.setMsg(err);
        response.setCode(err.isEmpty() ? ErrorCode.Success.getValue() : ErrorCode.Failed.getValue());
        response.setData(result);
        return response;
    }

    @Override
    public DeleteJobResponse deleteJob(String jobName, String jobGroup) {
        String err = "";
        boolean result = true;
        try {
            List<? extends Trigger> triggers = scheduler.getTriggersOfJob(JobKey.jobKey(jobName, jobGroup));
            if (triggers.size() > 0) {
                if (!"PAUSED".equals(scheduler.getTriggerState(TriggerKey.triggerKey(jobName, jobGroup)).name()))
                    scheduler.pauseTrigger(TriggerKey.triggerKey(jobName, jobGroup));
                scheduler.unscheduleJob(TriggerKey.triggerKey(jobName, jobGroup));
            }
            scheduler.deleteJob(JobKey.jobKey(jobName, jobGroup));
        } catch (SchedulerException e) {
            result = false;
            logger.error("deleteJob error ", e);
            err = e.getMessage();
        }
        DeleteJobResponse response = new DeleteJobResponse();
        response.setMsg(err);
        response.setCode(err.isEmpty() ? ErrorCode.Success.getValue() : ErrorCode.Failed.getValue());
        response.setData(result);
        return response;
    }

    @Override
    public AddJobResponse addJob(AddJobRequest addJobRequest) {

        String err = "";
        int result = 0;

        JobQueueType jobQueueType = null;
        try {
            jobQueueType = Enum.valueOf(JobQueueType.class, addJobRequest.getJobQueueKey());
        } catch (Exception ex) {
        }
        if (jobQueueType != null) {
            JobInfo jobInfo = new JobInfo();
            jobInfo.setId(addJobRequest.getJobId());
            jobInfo.setJobName(addJobRequest.getJobName());
            jobInfo.setJobGroup(addJobRequest.getJobQueueKey());
            if (jobQueueType.equals(JobQueueType.ups_job_queue)) {
                jobInfo.setJobClassName(UpsJob.class.getName());
            }
            jobInfo.setTriggerName(addJobRequest.getJobName());
            jobInfo.setTriggerGroup(addJobRequest.getJobQueueKey());
            jobInfo.setCron(addJobRequest.getCron());
            jobInfo.setNextFiretime(ymdhmsFORMAT.get().format(System.currentTimeMillis() + 60000));
            jobInfo.setJobDataMap(new JobDataMap());
            jobInfo.getJobDataMap().put("jobId", jobInfo.getId());
            jobInfo.getJobDataMap().put("jobQueueKey", addJobRequest.getJobQueueKey());

            int isJobExist = this.isJobExist(JobKey.jobKey(jobInfo.getJobName(), jobInfo.getJobGroup()));
            if (isJobExist == 1) {
                result = -1;
                err = jobInfo.getJobName() + "Job已经存在！";
            } else {
                try {
                    JobDetail jobDetail = null;
                    if (isJobExist == 0) {
                        jobDetail = scheduler.getJobDetail(JobKey.jobKey(jobInfo.getJobName(), jobInfo.getJobGroup()));
                    } else if (isJobExist == -1) {
                        jobDetail = JobBuilder.newJob((Class<? extends QuartzJobBean>) Class.forName(jobInfo.getJobClassName()))
                                .withIdentity(jobInfo.getJobName(), jobInfo.getJobGroup())
                                .withDescription(jobInfo.getDescription())
                                .usingJobData(jobInfo.getJobDataMap())
                                .storeDurably().build();
                    }
                    //如果jobInfo的cron表达式为空，则创建常规Job，反之创建周期Job
                    if (jobInfo.getCron() != null && !jobInfo.getCron().trim().isEmpty()) {
                        CronTrigger cronTrigger = TriggerBuilder.newTrigger()
                                .withIdentity(jobInfo.getTriggerName(), jobInfo.getTriggerGroup())
                                .withSchedule(CronScheduleBuilder.cronSchedule(jobInfo.getCron()))
                                .build();
                        scheduler.scheduleJob(jobDetail, cronTrigger);
                    } else {
                        Trigger trigger = TriggerBuilder.newTrigger()
                                .withIdentity(jobInfo.getJobName(), jobInfo.getJobGroup())
                                .startAt(ymdhmsFORMAT.get().parse(jobInfo.getNextFiretime()))
                                .withSchedule(SimpleScheduleBuilder.simpleSchedule().
                                        withRepeatCount(0))
                                .build();
                        scheduler.scheduleJob(jobDetail, trigger);
                    }
                } catch (ClassNotFoundException e) {
                    result = 1;
                    err = jobInfo.getId() + "," + jobInfo.getJobName() + " 任务对应的Class类不存在";
                } catch (SchedulerException e) {
                    result = 2;
                    err = jobInfo.getId() + "," + jobInfo.getJobName() + " Job调度失败";
                } catch (ParseException e) {
                    result = 3;
                    err = jobInfo.getId() + "," + jobInfo.getJobName() + " 时间转换出错";
                }
            }
        } else {
            err = "无效jobQueueKey";

        }
        AddJobResponse response = new AddJobResponse();
        response.setMsg(err);
        response.setCode(err.isEmpty() ? ErrorCode.Success.getValue() : ErrorCode.Failed.getValue());
        response.setData(result == 0);
        return response;
    }

    @Override
    public void notifyJobToExecute(String jobId, String jobQueueKey) {

        try {
            redisTemplate.opsForList().rightPush(jobQueueKey, jobId + "," + UUID.randomUUID().toString());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
