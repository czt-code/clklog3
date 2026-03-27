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

package com.zcunsoft.clklog.api.models.task;

import java.io.Serializable;
import java.time.Instant;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 任务进度模型
 */
@Getter
@Setter
@NoArgsConstructor
public class TaskProgress implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 4083650972320441594L;

	/**
	 * 任务Id
	 */
	String jobId;

	/**
	 * 实例id
	 */
	String instanceId;

	/**
	 * 完成百分比
	 */
	int percentage = 0;

	/**
	 * 开始时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	Instant startTime = Instant.now();

	/**
	 * 状态最后更新时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	Instant updateTime;

	/**
	 * 额外信息
	 */
	String remarks;

	public TaskProgress(String jobId, String instanceId, Instant updateTime) {
		this.jobId = jobId;
		this.instanceId = instanceId;
		this.updateTime = updateTime;
	}

	@SuppressWarnings("rawtypes")
	public TaskResult asFailed(String message) {
		TaskResult ret = new TaskResult();
		ret.setStartTime(this.getStartTime());
		ret.setJobId(this.getJobId());
		ret.setInstanceId(this.getInstanceId());
		ret.setUpdateTime(Instant.now());
		ret.setPercentage(100);
		ret.setMsg(message);
		ret.setRemarks(this.getRemarks());
		ret.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		return ret;
	}

	public void update(int percent) {
		if (percent >= 100) {
			this.percentage = 99;
		} else {
			this.percentage = percent;
		}
		this.updateTime = Instant.now();
	}

	public <T> TaskResult<T> asResult(T result) {
		TaskResult<T> ret = new TaskResult<T>();
		ret.setStartTime(this.getStartTime());
		ret.setJobId(this.getJobId());
		ret.setInstanceId(this.getInstanceId());
		ret.setUpdateTime(Instant.now());
		ret.setPercentage(100);
		ret.setResult(result);
		ret.setRemarks(this.getRemarks());
		ret.setCode(HttpStatus.OK.value());
		return ret;
	}

	public TaskProgress done() {
		this.updateTime = Instant.now();
		this.percentage = 100;
		this.code = HttpStatus.OK.value();
		return this;
	}

	/**
	 * 返回码 默认为102 PROCESSING
	 */
	int code = HttpStatus.PROCESSING.value();

	/**
	 * 异常信息
	 */
	String msg;

}
