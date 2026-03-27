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

package com.zcunsoft.clklog.api.controllers;

import java.util.Objects;

import javax.annotation.Resource;
import javax.validation.Valid;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.zcunsoft.clklog.api.models.task.TaskProgress;
import com.zcunsoft.clklog.api.models.task.TaskQuery;
import com.zcunsoft.clklog.api.services.IAsyncTaskService;
import com.zcunsoft.clklog.common.model.ResponseBase;
import com.zcunsoft.clklog.security.annotation.RequiresLogin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 异步进度控制器
 *
 */
@RestController
@RequestMapping(path = "task")
@Tag(name = "异步任务", description = "查询异步任务")
public class TaskController {

	@Resource
	IAsyncTaskService asyncTaskService;

	/**
	 * 异步任务查询
	 *
	 * @param taskQuery 异步任务查询模型
	 * @return 任务进度模型
	 */
	@RequiresLogin
	@Operation(summary = "异步进度查询")
	@RequestMapping(value = "/query", method = RequestMethod.POST)
	public ResponseBase<TaskProgress> queryTask(@Valid @RequestBody TaskQuery taskQuery) {
		TaskProgress o = asyncTaskService.findById(taskQuery.getInstanceId());
		if (Objects.isNull(o)) {
			return ResponseBase.fail(404, "未找到对应任务");
		} else {
			return ResponseBase.ok(o);
		}
	}

	/**
	 * 获取异步任务结果
	 *
	 * @param taskQuery 异步任务查询模型
	 * @return 任务进度模型
	 */
	@RequiresLogin
	@Operation(summary = "获取异步任务结果")
	@RequestMapping(value = "/fetch", method = RequestMethod.POST)
	public ResponseBase<TaskProgress> fetchResult(@Valid @RequestBody TaskQuery taskQuery) {
		TaskProgress o = asyncTaskService.fetchResult(taskQuery.getInstanceId());
		if (Objects.isNull(o)) {
			return ResponseBase.fail(404, "未找到对应任务");
		} else {
			return ResponseBase.ok(o);
		}
	}

}
