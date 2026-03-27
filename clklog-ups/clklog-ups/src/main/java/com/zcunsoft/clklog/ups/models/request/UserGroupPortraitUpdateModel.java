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


@Schema(description = "用户群画像规则修改参数类")
public class UserGroupPortraitUpdateModel {
	@Schema(description = "目标用户群画像Id", requiredMode = Schema.RequiredMode.REQUIRED, example = "4028e4e9927aeab301927aee1a1a0005")
	private String id;
	@Schema(description = "标签显示名", requiredMode = Schema.RequiredMode.REQUIRED, example = "用户VIP标签")
	private String displayName;
	@Schema(description = "计算规则JSON", requiredMode = Schema.RequiredMode.REQUIRED, example = "{\"x\":\"bb\"}")
	private String formula;
	/**
	 * 创建方式：群画像规则
	 */
	private String createType;
	public UserGroupPortraitUpdateModel(){
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDisplayName() {
		return displayName;
	}

	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getFormula() {
		return formula;
	}

	public void setFormula(String formula) {
		this.formula = formula;
	}

	public String getCreateType() {
		return createType;
	}

	public void setCreateType(String createType) {
		this.createType = createType;
	}
}
