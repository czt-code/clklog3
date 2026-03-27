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

package com.zcunsoft.clklog.manage.models.normalproperty;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.NotNull;

import com.zcunsoft.clklog.manage.handlers.PropertyDataType;
import com.zcunsoft.clklog.manage.handlers.PropertyType;
import com.zcunsoft.clklog.manage.handlers.Status;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
public class EditNormalPropertyRequest {

	@Schema(description = "基本属性ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "eb029af8-0e24-47d4-b992-3b5284ce4fc8")
	private String normalPropertyId;

	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "clklog")
	private String projectName;

//    @Schema(description = "属性名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "test")
//    @NotNull(message = "属性名称必填")
//    @Pattern(regexp = "^[$a-zA-Z][a-zA-Z0-9_]*[^_]$",message = "只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾")
//    private String name;

	@Schema(description = "属性显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "test")
	@NotNull(message = "属性显示名称必填")
	private String displayName;

	@Schema(description = "是否预设", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean isPreset;

	@Schema(description = "属性状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "启用/禁用")
	@NotNull(message = "属性状态必填")
	@Status
	@Deprecated
	private String status;

	@Schema(description = "属性类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "事件/用户")
	@NotNull(message = "属性类型必填")
	@PropertyType
	private String type;

	@Schema(description = "数据类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "string/number/boolean/datetime/json")
	@NotNull(message = "数据类型必填")
	@PropertyDataType
	private String dataType;

	@Schema(description = "精度", requiredMode = Schema.RequiredMode.REQUIRED, example = "0/1/2/3")
	private int precisions;

	@Schema(description = "分组", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String groupName;

	@Schema(description = "排序", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1")
	private Integer orderNum;

	@Schema(description = "单位", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String unit;

	@Schema(description = "标签", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private List<String> tag = new ArrayList<String>();

	@Schema(description = "备注", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "test")
	private String remark;

	@Schema(description = "是否显示", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean display;

	/**
	 * 是否通用属性
	 */
	@Schema(description = "是否通用", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean isCommon;

}
