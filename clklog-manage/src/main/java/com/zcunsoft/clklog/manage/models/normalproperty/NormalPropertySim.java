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

/**
 *
 */
package com.zcunsoft.clklog.manage.models.normalproperty;

import com.zcunsoft.clklog.manage.entity.mysql.TblNormalProperty;
import com.zcunsoft.clklog.manage.models.eventproperty.EventPropertyExtendInterface;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 基本属性简要信息
 */
@Data
public class NormalPropertySim {

	/**
	 * 基本属性ID
	 */
	@Schema(description = "基本属性ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "eb029af8-0e24-47d4-b992-3b5284ce4fc8")
	private String propertyId;

	/**
	 * 属性显示名称
	 */
	@Schema(description = "属性显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
	private String displayName;

	/**
	 * 属性标识符
	 */
	@Schema(description = "属性标识符", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
	private String name;

	/**
	 * 数据类型
	 */
	@Schema(description = "数据类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "STRING/DATETIME/NUMBER/BOOL/LIST")
	private String dataType;

	public static NormalPropertySim mapFrom(EventPropertyExtendInterface eventPropertyInterface) {
		NormalPropertySim normalPropertySim = new NormalPropertySim();
		normalPropertySim.setPropertyId(eventPropertyInterface.getPropertyId());
		normalPropertySim.setDisplayName(eventPropertyInterface.getPropertyDisplayName());
		normalPropertySim.setName(eventPropertyInterface.getPropertyName());
		normalPropertySim.setDataType(eventPropertyInterface.getDataType());
		return normalPropertySim;
	}

	public static NormalPropertySim mapFrom(TblNormalProperty tblNormalProperty) {
		NormalPropertySim normalPropertySim = new NormalPropertySim();
		normalPropertySim.setPropertyId(tblNormalProperty.getNormalPropertyId());
		normalPropertySim.setDisplayName(tblNormalProperty.getDisplayName());
		normalPropertySim.setName(tblNormalProperty.getName());
		normalPropertySim.setDataType(tblNormalProperty.getDataType());
		return normalPropertySim;
	}

}
