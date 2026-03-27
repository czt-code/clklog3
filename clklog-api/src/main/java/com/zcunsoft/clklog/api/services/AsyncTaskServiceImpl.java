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

package com.zcunsoft.clklog.api.services;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.zcunsoft.clklog.api.models.task.TaskProgress;
import com.zcunsoft.clklog.api.models.task.TaskResult;

import lombok.extern.slf4j.Slf4j;

/**
 * CompletableFuture实现的异步任务
 */
@Service
@Slf4j
public class AsyncTaskServiceImpl implements IAsyncTaskService {

	@Autowired
	private RedisTemplate<Object, Object> redisTemplate;

	private static final String TASK_PROGRESS_PREFIX = "task_progress_";
	private static final String TASK_RESULT_PREFIX = "task_result_";

	@Override
	public void updateProgress(String instanceId, int percent, String remarks) {
		String taskKey = taskProgressKey(instanceId);
		TaskProgress taskProgress = (TaskProgress) redisTemplate.opsForValue().get(taskKey);
		if (taskProgress != null) {
			taskProgress.setPercentage(percent);
			if (StringUtils.hasLength(remarks))
				taskProgress.setRemarks(remarks);
			redisTemplate.opsForValue().set(taskKey, taskProgress, 60, TimeUnit.MINUTES);
		}
	}

	@Override
	public <T> TaskProgress run(Function<String, ? extends T> asyncFunction) {
		String instanceId = UUID.randomUUID().toString();
		final TaskProgress taskProgress = new TaskProgress();
		taskProgress.setInstanceId(instanceId);
		final String taskKey = taskProgressKey(instanceId);
		final String resultKey = taskResultKey(instanceId);
		log.info("job:{}:start", taskProgress.getInstanceId());
		redisTemplate.opsForValue().set(taskKey, taskProgress, 60, TimeUnit.MINUTES);
		CompletableFuture.supplyAsync(() -> asyncFunction.apply(instanceId)).exceptionally(ex -> {
			log.error("job:{}:failed:{}", taskProgress.getInstanceId(), getExceptionMessage(ex));
			redisTemplate.opsForValue().set(taskKey, taskProgress.asFailed(ex.getLocalizedMessage()), 60,
					TimeUnit.MINUTES);
			return null;
		}).thenAccept(ret -> {
			log.info("job:{}:done", taskProgress.getInstanceId());
			redisTemplate.opsForValue().set(resultKey, taskProgress.asResult(ret), 60, TimeUnit.MINUTES);
			redisTemplate.opsForValue().set(taskKey, taskProgress.done(), 60, TimeUnit.MINUTES);
		});
		return taskProgress;
	}

	@SuppressWarnings("rawtypes")
	@Override
	public TaskProgress findById(String instanceId) {
		if (StringUtils.hasLength(instanceId)) {
			Object taskProgress = redisTemplate.opsForValue().get(taskProgressKey(instanceId));
			if (Objects.nonNull(taskProgress)) {
				TaskProgress progress = (TaskProgress) taskProgress;
//				if (progress.getPercentage() >= 100) {
//					return (TaskResult) taskProgress;
//				} else {
//					return progress;
//				}
				return progress;
			}
		}
		return null;
	}

	private String taskProgressKey(String instanceId) {
		return TASK_PROGRESS_PREFIX + instanceId;
	}

	public String taskResultKey(String instanceId) {
		return TASK_RESULT_PREFIX + instanceId;
	}

	/**
	 * 获取exception的详细错误信息。
	 *
	 * @param e 异常
	 * @return 异常信息
	 */
	public String getExceptionMessage(Throwable e) {
		StringWriter sw = new StringWriter();
		e.printStackTrace(new PrintWriter(sw, true));
		return sw.toString();
	}

	@SuppressWarnings("rawtypes")
	@Override
	public TaskProgress fetchResult(String instanceId) {
		if (StringUtils.hasLength(instanceId)) {
			Object taskProgress = redisTemplate.opsForValue().get(taskResultKey(instanceId));
			if (Objects.nonNull(taskProgress)) {
				return (TaskResult) taskProgress;
			}
		}
		return null;
	}

}
