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
import com.zcunsoft.clklog.manage.entity.mysql.TblBookmark;
import com.zcunsoft.clklog.manage.models.R;
import com.zcunsoft.clklog.manage.models.bookmark.BookmarkModel;
import com.zcunsoft.clklog.manage.models.bookmark.BookmarkPageResponse;
import com.zcunsoft.clklog.manage.models.bookmark.DeleteBookmarkRequest;
import com.zcunsoft.clklog.manage.models.bookmark.EditBookmarkRequest;
import com.zcunsoft.clklog.manage.models.bookmark.GetBookmarkRequest;
import com.zcunsoft.clklog.manage.models.bookmark.PageQueryBookmarkRequest;
import com.zcunsoft.clklog.manage.services.BookmarkService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 书签管理器
 *
 */
@RestController
@RequestMapping(path = "bookmark")
@Tag(name = "书签管理", description = "书签管理")
public class BookmarkController {

	@Resource
	BookmarkService bookmarkService;

	@Operation(summary = "获取书签详情")
	@RequestMapping(path = "/get", method = RequestMethod.POST)
	public R<BookmarkModel> getById(@RequestBody GetBookmarkRequest getBookmarkRequest, Authentication authentication) {
		LoginUser principal = (LoginUser) authentication.getPrincipal();
		return R.ok(BookmarkModel
				.mapFrom(bookmarkService.findByIdAndUser(getBookmarkRequest.getBookmarkId(), principal.getUsername())));
	}

	@Operation(summary = "添加书签")
	@RequestMapping(path = "/add", method = RequestMethod.POST)
	public R<GetBookmarkRequest> edit(@RequestBody @Valid BookmarkModel bookmarkModel, Authentication authentication) {
		LoginUser principal = (LoginUser) authentication.getPrincipal();
		TblBookmark domain = bookmarkModel.asDomainModel();
		domain.setCreator(principal.getUsername());
		bookmarkService.add(domain);
		return R.ok(new GetBookmarkRequest(domain.getBookmarkId()));
	}

	@SuppressWarnings("rawtypes")
	@Operation(summary = "编辑书签")
	@RequestMapping(path = "/edit", method = RequestMethod.POST)
	public R edit(@RequestBody @Valid EditBookmarkRequest editBookmarkRequest, Authentication authentication) {
		LoginUser principal = (LoginUser) authentication.getPrincipal();
		TblBookmark bookmark = bookmarkService.findByIdAndUser(editBookmarkRequest.getBookmarkId(),
				principal.getUsername());
		bookmark.setName(editBookmarkRequest.getName());
		bookmark.setRemark(editBookmarkRequest.getRemark());
		bookmark.setQueryParams(editBookmarkRequest.getQueryParams());
		bookmark.setTimeSection(editBookmarkRequest.getTimeSection());
		bookmarkService.edit(bookmark);
		return R.ok();
	}

	@SuppressWarnings("rawtypes")
	@Operation(summary = "删除书签书签")
	@RequestMapping(path = "/delete", method = RequestMethod.POST)
	public R delete(@RequestBody DeleteBookmarkRequest deleteBookmarkRequest, Authentication authentication) {
		LoginUser principal = (LoginUser) authentication.getPrincipal();
		String[] ids = Convert.toStrArray(",", deleteBookmarkRequest.getBookmarkIds());
		bookmarkService.delete(principal.getUsername(), ids);
		return R.ok();
	}

	@Operation(summary = "分页获取书签列表")
	@RequestMapping(path = "/getPageList", method = RequestMethod.POST)
	public R<BookmarkPageResponse> getPageList(@RequestBody PageQueryBookmarkRequest pageQueryBookmarkRequest,
			Authentication authentication) {
		LoginUser principal = (LoginUser) authentication.getPrincipal();
		Page<TblBookmark> pageResult = bookmarkService.pageFind(pageQueryBookmarkRequest.getProjectName(),
				pageQueryBookmarkRequest.getCatetory(), pageQueryBookmarkRequest.getName(), principal.getUsername(),
				pageQueryBookmarkRequest.asPageable(Sort.by(Sort.Direction.DESC, "createTime")));

		return R.ok(new BookmarkPageResponse(pageResult.getTotalElements(),
				pageResult.getContent().stream().map(b -> BookmarkModel.mapFrom(b)).collect(Collectors.toList())));
	}

}
