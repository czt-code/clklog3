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

package com.zcunsoft.clklog.manage.entity.mysql;

import java.sql.Timestamp;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import lombok.Data;

/**
 * 书签
 *
 */
@Entity(name = "tbl_bookmark")
@Data
public class TblBookmark {

	/**
	 * 书签ID
	 */
	@Id
	@Column(length = 36)
	private String bookmarkId = UUID.randomUUID().toString();

	/**
	 * 项目编码
	 */
	@Column(length = 40)
	@NotNull(message="项目编码不能为空")
	private String projectName;

	/**
	 * 书签名称
	 */
	@NotNull(message = "书签名称不能为空")
	private String name;

	/**
	 * 类型
	 */
	private String category;

	/**
	 * 时间区间
	 */
	private String timeSection;

	/**
	 * 查询参数
	 */
	@Column(columnDefinition = "TEXT")
	@NotEmpty(message = "查询参数不能为空")
	private String queryParams;

	/**
	 * 备注
	 */
	@Column(columnDefinition = "TEXT")
	private String remark;

	/**
	 * 创建人
	 */
	private String creator;

	/**
	 * 创建时间
	 */
	@Column
	private Timestamp createTime = new Timestamp(System.currentTimeMillis());

	@Column
	private Timestamp updateTime;
}
