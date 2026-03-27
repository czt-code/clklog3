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

package com.zcunsoft.clklog.ups.models.request;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 标签定义
 */
@Schema(description = "状态启用暂停参数类")
public class UserTagStatusModel {
	@Schema(description = "数据id", requiredMode = Schema.RequiredMode.REQUIRED, example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String id;
	/**
	 * 标签状态 启用，暂停
	 */
	@Schema(description = "标签状态(启用，暂停)", requiredMode = Schema.RequiredMode.REQUIRED, example = "启用")
	private String status;

	public UserTagStatusModel(){
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
}
