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

package com.zcunsoft.clklog.manage.models.bookmark;

import java.sql.Timestamp;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zcunsoft.clklog.manage.entity.mysql.TblBookmark;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 书签信息
 */
@Data
public class BookmarkModel {

	/**
	 * 书签ID
	 */
	private String bookmarkId;

	/**
	 * 项目编码
	 */
	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "clklog")
	@NotNull(message = "项目编码不能为空")
	private String projectName;

	/**
	 * 书签名称
	 */
	@Schema(description = "书签名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "test")
	@NotNull(message = "书签名称不能为空")
	private String name;

	/**
	 * 类型
	 */
	@Schema(description = "书签类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "事件分析")
	private String category;

	/**
	 * 时间区间
	 */
	@Schema(description = "统计时间段", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 - 2024-04-15")
	private String timeSection;

	/**
	 * 查询参数
	 */
	@Schema(description = "查询参数", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotEmpty(message = "查询参数不能为空")
	private String queryParams;

	/**
	 * 备注
	 */

	@Schema(description = "备注", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
	private String remark;

	/**
	 * 创建人
	 */
	@Schema(description = "创建者", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "admin")
	private String creator;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 12:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Timestamp createTime;

	/**
	 * 更新时间
	 */
	@Schema(description = "更新时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 12:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Timestamp updateTime;

	public static BookmarkModel mapFrom(TblBookmark tblBookmark) {
		BookmarkModel ret = new BookmarkModel();
		ret.setBookmarkId(tblBookmark.getBookmarkId());
		ret.setCategory(tblBookmark.getCategory());
		ret.setCreateTime(tblBookmark.getCreateTime());
		ret.setCreator(tblBookmark.getCreator());
		ret.setName(tblBookmark.getName());
		ret.setProjectName(tblBookmark.getProjectName());
		ret.setQueryParams(tblBookmark.getQueryParams());
		ret.setRemark(tblBookmark.getRemark());
		ret.setTimeSection(tblBookmark.getTimeSection());
		ret.setUpdateTime(tblBookmark.getUpdateTime());
		return ret;
	}

	public TblBookmark asDomainModel() {
		TblBookmark ret = new TblBookmark();
		ret.setCategory(this.category);
		ret.setCreator(this.creator);
		ret.setName(this.name);
		ret.setProjectName(this.projectName);
		ret.setQueryParams(this.queryParams);
		ret.setRemark(this.remark);
		ret.setTimeSection(this.timeSection);
		ret.setUpdateTime(ret.getCreateTime());
		return ret;
	}

}
