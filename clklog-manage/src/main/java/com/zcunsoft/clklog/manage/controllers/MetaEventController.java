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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import javax.validation.Validator;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.enums.CellExtraTypeEnum;
import com.zcunsoft.clklog.common.model.LoginUser;
import com.zcunsoft.clklog.manage.cfg.CacheConfiguration;
import com.zcunsoft.clklog.manage.commons.Convert;
import com.zcunsoft.clklog.manage.models.R;
import com.zcunsoft.clklog.manage.models.eventproperty.GroupedEvent;
import com.zcunsoft.clklog.manage.models.eventproperty.GroupedEvents;
import com.zcunsoft.clklog.manage.models.metaevent.AddMetaEventRequest;
import com.zcunsoft.clklog.manage.models.metaevent.AddMetaEventResponseData;
import com.zcunsoft.clklog.manage.models.metaevent.DeleteMetaEventRequest;
import com.zcunsoft.clklog.manage.models.metaevent.EditMetaEventRequest;
import com.zcunsoft.clklog.manage.models.metaevent.GetMetaEventBaseRequest;
import com.zcunsoft.clklog.manage.models.metaevent.GetMetaEventRequest;
import com.zcunsoft.clklog.manage.models.metaevent.GetMetaEventTagListResponse;
import com.zcunsoft.clklog.manage.models.metaevent.ImportMetaEvent;
import com.zcunsoft.clklog.manage.models.metaevent.ImportMetaEventListener;
import com.zcunsoft.clklog.manage.models.metaevent.MetaEventDetail;
import com.zcunsoft.clklog.manage.models.metaevent.MetaEventSim;
import com.zcunsoft.clklog.manage.models.metaevent.QueryMetaEventRequest;
import com.zcunsoft.clklog.manage.models.metaevent.QueryMetaEventResponseData;
import com.zcunsoft.clklog.manage.services.IMetaEventService;
import com.zcunsoft.clklog.manage.services.INormalPropertyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 事件管理控制器
 *
 */
@RestController
@RequestMapping(path = "meta/event")
@Tag(name = "事件管理", description = "事件管理")
public class MetaEventController {

	@Resource
	IMetaEventService metaEventService;

	@Resource
	INormalPropertyService normalPropertyService;

	@Operation(summary = "获取事件详情")
	@RequestMapping(path = "/get", method = RequestMethod.POST)
	public R<MetaEventDetail> get(@RequestBody GetMetaEventRequest getMetaEventRequest) {
		return R.ok(metaEventService.getMetaEvent(getMetaEventRequest.getMetaEventId()));
	}

	@Operation(summary = "添加事件")
	@RequestMapping(path = "/add", method = RequestMethod.POST)
	@CacheEvict(cacheNames = { CacheConfiguration.EVENT_PROPERTIES }, allEntries = true)
	public R<AddMetaEventResponseData> add(@RequestBody @Valid AddMetaEventRequest addMetaEventRequest,
			Authentication authentication) {
		return R.ok(new AddMetaEventResponseData(metaEventService
				.addMetaEvent(((LoginUser) authentication.getPrincipal()).getUsername(), addMetaEventRequest)));
	}

	@SuppressWarnings("rawtypes")
	@Operation(summary = "编辑事件")
	@RequestMapping(path = "/edit", method = RequestMethod.POST)
	@CacheEvict(cacheNames = { CacheConfiguration.EVENT_PROPERTIES }, allEntries = true)
	public R edit(@RequestBody @Valid EditMetaEventRequest editMetaEventRequest, Authentication authentication) {
		metaEventService.editMetaEvent(((LoginUser) authentication.getPrincipal()).getUsername(), editMetaEventRequest);
		return R.ok();
	}

	@Operation(summary = "删除事件")
	@RequestMapping(path = "/delete", method = RequestMethod.POST)
	@CacheEvict(cacheNames = { CacheConfiguration.EVENT_PROPERTIES }, allEntries = true)
	public R<Integer> delete(@RequestBody DeleteMetaEventRequest delMetaEventRequest, Authentication authentication) {
		String[] ids = Convert.toStrArray(",", delMetaEventRequest.getMetaEventIds());
		return R.ok(metaEventService.deleteMetaEvent(((LoginUser) authentication.getPrincipal()).getUsername(), ids));
	}

	@Operation(summary = "分页获取事件列表")
	@RequestMapping(path = "/getPageList", method = RequestMethod.POST)
	public R<QueryMetaEventResponseData> getPageList(@RequestBody QueryMetaEventRequest queryMetaEventRequest) {
		return R.ok(metaEventService.getMetaEventPageList(queryMetaEventRequest));
	}

	@Operation(summary = "获取事件标签列表")
	@RequestMapping(path = "/getTagList", method = RequestMethod.POST)
	public GetMetaEventTagListResponse getTagList(@RequestBody GetMetaEventBaseRequest getMetaEventBaseRequest) {
		return metaEventService.getMetaEventTagList(getMetaEventBaseRequest);
	}

	@Operation(summary = "获取事件分组列表")
	@RequestMapping(path = "/getGroupNameList", method = RequestMethod.POST)
	public R<List<String>> getGroupNameList(@RequestBody GetMetaEventBaseRequest getMetaEventBaseRequest) {
		return R.ok(metaEventService.getMetaEventGroupNameList(getMetaEventBaseRequest.getProjectName()));
	}

	@Operation(summary = "获取属性分组树")
	@RequestMapping(path = "/getGroupedProperties", method = RequestMethod.POST)
	public R<GroupedEvents> getGroupedProperties(@RequestBody GetMetaEventBaseRequest getMetaEventBaseRequest) {
		return R.ok(metaEventService.getGroupedProperties(getMetaEventBaseRequest.getProjectName()));
	}

	@Operation(summary = "获取事件列表")
	@RequestMapping(path = "/getList", method = RequestMethod.POST)
	public R<List<MetaEventSim>> getList(@Valid @RequestBody GetMetaEventBaseRequest getMetaEventBaseRequest) {
		return R.ok(metaEventService.getMetaEventList(getMetaEventBaseRequest.getProjectName()));
	}

	@Operation(summary = "导入事件")
	@RequestMapping(path = "/importData", method = RequestMethod.POST)
	@CacheEvict(cacheNames = { CacheConfiguration.EVENT_PROPERTIES }, allEntries = true)
	public R<Integer> importData(@RequestPart(value = "file") MultipartFile file,
			@RequestPart(value = "projectName") String projectName, Authentication authentication) {
		final int headRowNum = 3;
		List<ImportMetaEvent> eventList = new ArrayList<>();
		try {
			ImportMetaEventListener listener = new ImportMetaEventListener(headRowNum);
			EasyExcel.read(file.getInputStream(), ImportMetaEvent.class, listener).extraRead(CellExtraTypeEnum.MERGE)
					.sheet().headRowNumber(headRowNum).doRead();
			eventList = listener.getList();
		} catch (IOException e) {
			e.printStackTrace();
			throw new IllegalArgumentException(e.getMessage());
		}
		Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
		if (eventList.size() > 0) {
			int idx = headRowNum + 1;
			for (ImportMetaEvent model : eventList) {
				// TODO: validator 返回两次错误
				Set<ConstraintViolation<ImportMetaEvent>> violations = validator.validate(model);
				if (!violations.isEmpty()) {
					String friendlyMsg = String.join(";", violations.stream().map(error -> error.getMessage())
							.distinct().collect(Collectors.toList()));
					throw new IllegalArgumentException("第" + idx + "行：" + friendlyMsg);
				}
				idx++;
			}
		}
		return R.ok(metaEventService.importMetaEvent(((LoginUser) authentication.getPrincipal()).getUsername(),
				eventList, projectName));
	}

}
