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

package com.zcunsoft.clklog.manage.models;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.zcunsoft.clklog.manage.services.SortUtils;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 分页请求
 */
public abstract class PageQuery {

	/**
	 * 页码
	 */
	@Schema(description = "页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	private int pageNum;

	/**
	 * 页长
	 */
	@Schema(description = "页长", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
	private int pageSize;

	/**
	 * 排序属性
	 */
	@Schema(description = "排序属性", requiredMode = Schema.RequiredMode.REQUIRED, example = "orderNum/createTime")
	private String sortName;

	/**
	 * 顺序
	 */
	@Schema(description = "顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "desc/asc")
	private String sortOrder;

	public int getPageNum() {
		return pageNum;
	}

	public void setPageNum(int pageNum) {
		this.pageNum = pageNum;
	}

	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}

	public String getSortName() {
		return sortName;
	}

	public void setSortName(String sortName) {
		this.sortName = sortName;
	}

	public String getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(String sortOrder) {
		this.sortOrder = sortOrder;
	}

	public Pageable asPageable(Sort defaultSort) {
		Sort sort = SortUtils.getSort(this.sortName, this.sortOrder);
		if (sort == null) {
			sort = defaultSort;
		}
		return PageRequest.of(this.pageNum - 1, this.pageSize, sort);
	}

}
