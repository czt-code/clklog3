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

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 书签编辑模型
 *
 */
@Data
public class EditBookmarkRequest {

	/**
	 * 书签ID
	 */
	@NotNull(message = "书签id不能为空")
	private String bookmarkId;

	/**
	 * 书签名称
	 */
	@NotEmpty(message = "书签名称不能为空")
	private String name;

	/**
	 * 书签备注
	 */
	private String remark;

	/**
	 * 查询参数
	 */
	@Schema(description = "查询参数", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotEmpty(message = "查询参数不能为空")
	private String queryParams;


	/**
	 * 时间区间
	 */
	@Schema(description = "统计时间段", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 - 2024-04-15")
	private String timeSection;

}
