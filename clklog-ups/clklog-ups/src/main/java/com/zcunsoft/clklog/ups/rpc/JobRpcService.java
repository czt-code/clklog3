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

import com.zcunsoft.clklog.ups.rpc.common.JobRpcStatus;

public interface JobRpcService {

	/**
	 * 业务触发添加任务
	 * @param jobId
	 * @param jobName
	 * @param jobQueueKey
	 * @param cron
	 */
	public boolean addRpcJob(String jobId,String jobName,String jobQueueKey,String cron);

	/**
	 * 更新任务调度时间
	 * @param jobName
	 * @param jobQueueKey
	 * @param cron
	 */
	public boolean reScheduleRpcJob(String jobId, String jobName, String jobQueueKey, String cron);

	/**
	 * 删除任务
	 * @param jobId
	 * @param jobQueueKey
	 * @return
	 */
	public boolean deleteRpcJob(String jobId, String jobName, String jobQueueKey);

	/**
	 * 定时触发 callRunner
	 * @param jobQueueKey
	 */
	public void loopCallJobRunner(String jobQueueKey);

	/**
	 * 更新task状态
	 * @param jobQueueKey
	 * @param taskId
	 * @param status
	 * @param msg
	 */
	public void putRpcJobStatus(String jobQueueKey, String taskId, JobRpcStatus status, String msg);


	public boolean getAllRpcJob();

	/**
	 * 停止
	 * @param jobId
	 * @param jobName
	 * @param jobQueueKey
	 * @return
	 */
	public boolean pauseRpcJob(String jobId, String jobName, String jobQueueKey);

	/**
	 * 恢复
	 * @param jobId
	 * @param jobName
	 * @param jobQueueKey
	 * @return
	 */
	public boolean resumeRpcJob(String jobId, String jobName, String jobQueueKey);

}
