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

import java.util.function.Function;

import com.zcunsoft.clklog.api.models.task.TaskProgress;

/**
 * CompletableFuture实现的异步任务接口.
 */
public interface IAsyncTaskService {

	/**
	 * 更新任务进度
	 *
	 * @param instanceId 任务实例ID
	 * @param percent    进度(0-100)
	 * @param remarks    备注
	 */
	void updateProgress(String instanceId, int percent, String remarks);

	/**
	 * 执行异步任务
	 *
	 * @param <T>           返回类型
	 * @param asyncFunction 任务方法体
	 * @return 任务进度模型 task progress
	 */
	<T> TaskProgress run(Function<String, ? extends T> asyncFunction);

	/**
	 * 查询任务进度
	 *
	 * @param instanceId 实例id
	 * @return 任务进度模型
	 */
	TaskProgress findById(String instanceId);

	/**
	 * 获取任务返回值
	 *
	 * @param instanceId 实例id
	 * @return 任务进度模型
	 */
	TaskProgress fetchResult(String instanceId);

}
