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


@Schema(description = "用户群画像复制参数类")
public class UserGroupPortraitCopyModel {
	@Schema(description = "数据id", requiredMode = Schema.RequiredMode.REQUIRED, example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String id;
	@Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "名称")
	private String name;

	public UserGroupPortraitCopyModel(){
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
