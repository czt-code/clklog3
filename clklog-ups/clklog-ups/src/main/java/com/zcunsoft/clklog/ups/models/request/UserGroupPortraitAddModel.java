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
 * 用户群画像
 */
@Schema(description = "目标用户群画像新增参数类")
public class UserGroupPortraitAddModel {
	@Schema(description = "数据所属项目", requiredMode = Schema.RequiredMode.REQUIRED, example = "货清清")
	private String projectName;
	@Schema(description = "标签显示名", requiredMode = Schema.RequiredMode.REQUIRED, example = "用户VIP标签")
	private String displayName;
	@Schema(description = "计算规则JSON",requiredMode = Schema.RequiredMode.REQUIRED, example = "{\"x\":\"bb\"}")
	private String formula;
	/**
	 * 创建方式：群画像规则
	 */
	private String createType;

	public UserGroupPortraitAddModel(){
	}

	public String getProjectName() {
		return projectName;
	}

	public void setProjectName(String projectName) {
		this.projectName = projectName;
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
