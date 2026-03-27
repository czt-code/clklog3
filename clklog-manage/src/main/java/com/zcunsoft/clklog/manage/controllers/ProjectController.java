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

package com.zcunsoft.clklog.manage.controllers;

import com.zcunsoft.clklog.manage.models.project.*;
import com.zcunsoft.clklog.manage.services.IManageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 项目管理
 */
@RestController
@RequestMapping(path = "project")
@Tag(name = "项目管理", description = "项目管理")
public class ProjectController {

	@Resource
	IManageService manageService;

	@Operation(summary = "获取项目详情")
	@RequestMapping(path = "/get", method = RequestMethod.POST)
	public GetProjectResponse get(@RequestBody GetProjectRequest getProjectRequest) {
		return manageService.getProject(getProjectRequest);
	}

	@Operation(summary = "添加项目")
	@RequestMapping(path = "/add", method = RequestMethod.POST)
	public AddProjectResponse add(@Valid @RequestBody AddProjectRequest addProjectRequest) {
		return manageService.addProject(addProjectRequest);
	}

	@SuppressWarnings("rawtypes")
	@Operation(summary = "编辑项目")
	@RequestMapping(path = "/edit", method = RequestMethod.POST)
	public EditProjectResponse edit(@Valid @RequestBody EditProjectRequest editProjectRequest) {
		EditProjectResponse editProjectResponse = manageService.editProject(editProjectRequest);
		return editProjectResponse;
	}

	@SuppressWarnings("rawtypes")
	@Operation(summary = "删除项目")
	@RequestMapping(path = "/delete", method = RequestMethod.POST)
	public DeleteProjectResponse delete(@RequestBody DeleteProjectRequest delProjectRequest) {
		DeleteProjectResponse deleteProjectResponse = manageService.deleteProject(delProjectRequest);
		return deleteProjectResponse;
	}

	@Operation(summary = "获取项目列表")
	@RequestMapping(path = "/getlist", method = RequestMethod.POST)
	public QueryProjectResponse getlist(@RequestBody QueryProjectRequest queryProjectRequest) {
		return manageService.getProjectPageList(queryProjectRequest);
	}

	@Operation(summary = "获取授权项目")
	@RequestMapping(path = "/getMyList", method = RequestMethod.POST)
	public GetProjectListResponse getMyList() {
		return manageService.getProjectList();
	}
}
