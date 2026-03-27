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

import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.zcunsoft.clklog.common.model.LoginUser;
import com.zcunsoft.clklog.manage.commons.Convert;
import com.zcunsoft.clklog.manage.entity.mysql.TblFunnel;
import com.zcunsoft.clklog.manage.models.R;
import com.zcunsoft.clklog.manage.models.funnel.DeleteFunnelRequest;
import com.zcunsoft.clklog.manage.models.funnel.EditFunnelRequest;
import com.zcunsoft.clklog.manage.models.funnel.FunnelModel;
import com.zcunsoft.clklog.manage.models.funnel.FunnelPageResponse;
import com.zcunsoft.clklog.manage.models.funnel.GetFunnelRequest;
import com.zcunsoft.clklog.manage.models.funnel.PageQueryFunnelRequest;
import com.zcunsoft.clklog.manage.services.FunnelService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 漏斗管理
 *
 */
@RestController
@RequestMapping(path = "funnel")
@Tag(name = "漏斗管理", description = "漏斗管理")
public class FunnelController {

	@Resource
	FunnelService funnelService;

	@Operation(summary = "获取漏斗详情")
	@RequestMapping(path = "/get", method = RequestMethod.POST)
	public R<FunnelModel> getById(@RequestBody GetFunnelRequest getFunnelRequest, Authentication authentication) {
		LoginUser principal = (LoginUser) authentication.getPrincipal();
		return R.ok(
				FunnelModel.mapFrom(funnelService.findById(getFunnelRequest.getFunnelId()), principal.getUsername()));
	}

	@Operation(summary = "添加漏斗")
	@RequestMapping(path = "/add", method = RequestMethod.POST)
	public R<GetFunnelRequest> edit(@RequestBody @Valid FunnelModel funnelModel, Authentication authentication) {
		LoginUser principal = (LoginUser) authentication.getPrincipal();
		TblFunnel domain = funnelModel.asDomainModel();
		domain.setCreator(principal.getUsername());
		funnelService.add(domain);
		return R.ok(new GetFunnelRequest(domain.getFunnelId()));
	}

	@SuppressWarnings("rawtypes")
	@Operation(summary = "编辑漏斗")
	@RequestMapping(path = "/edit", method = RequestMethod.POST)
	public R edit(@RequestBody @Valid EditFunnelRequest editFunnelRequest, Authentication authentication) {
		LoginUser principal = (LoginUser) authentication.getPrincipal();
		TblFunnel bookmark = funnelService.findByIdAndUser(editFunnelRequest.getFunnelId(), principal.getUsername());
		bookmark.setName(editFunnelRequest.getName());
		bookmark.setRemark(editFunnelRequest.getRemark());
		bookmark.setQueryParams(editFunnelRequest.getQueryParams());
		bookmark.setFunnelWindow(editFunnelRequest.getFunnelWindow());
		funnelService.edit(bookmark);
		return R.ok();
	}

	@SuppressWarnings("rawtypes")
	@Operation(summary = "删除漏斗")
	@RequestMapping(path = "/delete", method = RequestMethod.POST)
	public R delete(@RequestBody DeleteFunnelRequest deleteFunnelRequest, Authentication authentication) {
		LoginUser principal = (LoginUser) authentication.getPrincipal();
		String[] ids = Convert.toStrArray(",", deleteFunnelRequest.getFunnelIds());
		funnelService.delete(principal.getUsername(), ids);
		return R.ok();
	}

	@Operation(summary = "分页获取漏斗列表")
	@RequestMapping(path = "/getPageList", method = RequestMethod.POST)
	public R<FunnelPageResponse> getPageList(@RequestBody PageQueryFunnelRequest pageQueryFunnelRequest,
			Authentication authentication) {
		final LoginUser principal = (LoginUser) authentication.getPrincipal();
		Page<TblFunnel> pageResult = funnelService.pageFind(pageQueryFunnelRequest.getProjectName(),
				pageQueryFunnelRequest.getName(), principal.getUsername(),
				pageQueryFunnelRequest.asPageable(Sort.by(Sort.Direction.DESC, "createTime")));

		return R.ok(new FunnelPageResponse(pageResult.getTotalElements(), pageResult.getContent().stream()
				.map(b -> FunnelModel.mapFrom(b, principal.getUsername())).collect(Collectors.toList())));
	}

}
