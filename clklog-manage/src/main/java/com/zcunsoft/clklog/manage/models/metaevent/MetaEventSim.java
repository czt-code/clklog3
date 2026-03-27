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
package com.zcunsoft.clklog.manage.models.metaevent;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.zcunsoft.clklog.manage.models.normalproperty.NormalPropertySim;

/**
 * 元事件简要信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetaEventSim {

//	@Schema(description = "事件id", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
//	private String eventId;

	/**
	 * 事件名称
	 */
	@Schema(description = "事件名称", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "login")
	private String name;

	/**
	 * 事件显示
	 */
	@Schema(description = "事件显示", requiredMode = Schema.RequiredMode.REQUIRED)
	private String displayName;

	/**
	 * 排序号
	 */
	@JsonIgnore
	private int orderNum;
	
	/**
	 * 属性列表
	 */
	@Schema(description = "属性列表", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private List<NormalPropertySim> propertyList;

}
