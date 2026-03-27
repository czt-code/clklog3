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

package com.zcunsoft.clklog.ups.rpc;

import com.zcunsoft.clklog.common.utils.StringUtils;
import com.zcunsoft.clklog.ups.handler.R;
import com.zcunsoft.clklog.ups.rpc.cfg.JobRpcConfig;
import com.zcunsoft.clklog.ups.rpc.common.JobRpcConstants;
import com.zcunsoft.clklog.ups.rpc.common.JobRpcRequest;
import com.zcunsoft.clklog.ups.rpc.common.JobRpcResult;
import com.zcunsoft.clklog.ups.rpc.common.JobRpcStatus;
import com.zcunsoft.clklog.ups.services.JobRunner;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Slf4j
public class JobRpcServiceImpl implements JobRpcService {

	private final JobRpcConfig jobRpcConfig;
	private final JobRunner jobRunner;
	private final RestTemplate restTemplate;
	private final StringRedisTemplate stringRedisTemplate;

	public JobRpcServiceImpl(JobRpcConfig jobRpcConfig, JobRunner jobRunner, RestTemplate restTemplate, StringRedisTemplate stringRedisTemplate) {
		this.jobRpcConfig = jobRpcConfig;
		this.jobRunner = jobRunner;
		this.restTemplate = restTemplate;
		this.stringRedisTemplate = stringRedisTemplate;
	}

	@Override
	public boolean addRpcJob(String jobId,String jobName,String jobQueueKey,String cron) {
		if(!jobRpcConfig.isEnable()){
			log.info("addRpcJob功能 未开启,jobName:{},jobId:{}",jobName, jobId);
			return false;
		}
		JobRpcRequest request = new JobRpcRequest(jobId, jobName, jobQueueKey, cron);
		try {
			ResponseEntity<R> response = makeRequestWithRetry(jobRpcConfig.getUrl()+"/job/add", request, 3);
			if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody().getCode() == 200) {
				Boolean data = (Boolean) response.getBody().getData();
				log.info("addRpcJob 请求成功，添加任务{},jobId:{}",(data != null && data?"成功":"失败"), jobId);
				return data != null && data;
			}else{
				if(StringUtils.contains(response.getBody().getMsg(),"已经存在")){
					log.info("addRpcJob 请求成功，任务已存在,jobId:{}", jobId);
					return true;
				}
				log.warn("addRpcJob 请求失败-{}，添加任务,jobId:{}，resBody：{}",response.getBody().getMsg(),jobId, response.getBody().toString());
			}
		}catch (Exception e){
			e.printStackTrace();
			log.error("addRpcJob 请求异常，jobId:{}，msg：{}", jobId, e.getMessage(), e);
		}
		return false;
	}

	@Override
	public boolean reScheduleRpcJob(String jobId, String jobName, String jobQueueKey, String cron) {
		if(!jobRpcConfig.isEnable()){
			log.info("putRpcJob功能 未开启,jobName:{}",jobName);
			return false;
		}
		JobRpcRequest request = new JobRpcRequest(jobId, jobName, jobQueueKey, cron);
		try {
			ResponseEntity<R> response = makeRequestWithRetry(jobRpcConfig.getUrl()+"/job/reschedule", request, 3);
			if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody().getCode() == 200) {
				Boolean data = (Boolean) response.getBody().getData();
				log.info("putRpcJob 请求成功，更新任务{},jobId:{}",(data != null && data?"成功":"失败"), jobId);
				return data != null && data;
			}else{
				log.warn("putRpcJob 请求失败-{}，更新任务,jobId:{}，resBody：{}",response.getBody().getMsg(),jobId, response.getBody().toString());
			}
		}catch (Exception e){
			e.printStackTrace();
			log.error("putRpcJob 请求异常，jobId:{}，msg：{}", jobId, e.getMessage(), e);
		}
		return false;
	}

	@Override
	public boolean deleteRpcJob(String jobId, String jobName, String jobQueueKey) {
		if(!jobRpcConfig.isEnable()){
			log.info("deleteRpcJob功能 未开启,jobName:{}",jobName);
			return false;
		}
		JobRpcRequest request = new JobRpcRequest(jobId, jobName, jobQueueKey, null);
		try {
			ResponseEntity<R> response = makeRequestWithRetry(jobRpcConfig.getUrl()+"/job/delete", request, 3);
			if (response != null && response.getStatusCode().is2xxSuccessful() && response.getBody().getCode() == 200) {
				Boolean data = (Boolean) response.getBody().getData();
				log.info("deleteRpcJob 请求成功，更新任务{},jobId:{}",(data != null && data?"成功":"失败"), jobId);
				return data != null && data;
			}else{
				log.warn("deleteRpcJob 请求失败-{}，更新任务,jobId:{}，resBody：{}",response.getBody().getMsg(),jobId, response.getBody().toString());
			}
		}catch (Exception e){
			e.printStackTrace();
			log.error("deleteRpcJob 请求异常，jobId:{}，msg：{}", jobId, e.getMessage(), e);
		}
		return false;
	}

	@Override
	public void loopCallJobRunner(String jobQueueKey){
		if(!jobRpcConfig.isEnable()){
			log.info("rpcJob功能 未开启,jobQueueKey:{}",jobQueueKey);
		}
		while (true){
			String value = stringRedisTemplate.opsForList().leftPop(jobQueueKey);
			if(StringUtils.isBlank(value)){
				return;
			}
			//<jobId>,<taskId>
			String[] arr = value.split(",");
			String jobId = arr[0];
			String taskId = arr[1];
			try {
				//1、更新状态
				putRpcJobStatus(JobRpcConstants.JOB_STATUS_QUEUE, taskId, JobRpcStatus.Running, "开始");
				//2、runner
				JobRpcResult invoked = jobRunner.invokeJob(jobId);
				//3、更新结果状态
				putRpcJobStatus(JobRpcConstants.JOB_STATUS_QUEUE, taskId, invoked.getStatus(), invoked.getMsg());
			} catch (Exception e) {
                log.error("",e);
				putRpcJobStatus(JobRpcConstants.JOB_STATUS_QUEUE, taskId, JobRpcStatus.Error, e.getMessage());
			}
		}
	}

	@Override
	public void putRpcJobStatus(String jobQueueKey, String taskId, JobRpcStatus status, String msg) {
		stringRedisTemplate.opsForList().rightPush(jobQueueKey,String.format("%s,%s,%s",taskId,status.toString(),msg));
	}

	@Override
	public boolean getAllRpcJob() {
		return false;
	}

	@Override
	public boolean pauseRpcJob(String jobId, String jobName, String jobQueueKey) {
		return false;
	}

	@Override
	public boolean resumeRpcJob(String jobId, String jobName, String jobQueueKey) {
		return false;
	}

	private ResponseEntity<R> makeRequestWithRetry(String url, JobRpcRequest request, int maxRetries) {
		log.info("url:{},reqParam:{}",url,request.toString());
		int attempts = 0;
		while (attempts < maxRetries) {
			try {
				return restTemplate.postForEntity(url, request, R.class);
			} catch (HttpClientErrorException | ResourceAccessException ex) {
				attempts++;
				if (attempts >= maxRetries) {
					throw ex; // 超过最大重试次数后抛出异常
				}
				try {
					Thread.sleep(2000); // 重试前等待
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IllegalStateException("Retry interrupted", e);
				}
			}

		}
		return null; // 理论上不会执行到这里
	}

}
