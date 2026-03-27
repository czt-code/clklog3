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

package com.zcunsoft.clklog.manage.models.eventproperty;

import java.util.ArrayList;
import java.util.List;

import com.zcunsoft.clklog.manage.models.metaevent.MetaEventSim;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 事件分组
 */
@Data
public class GroupedEvent {

	/**
	 * 组名
	 */
	@Schema(description = "组名", requiredMode = Schema.RequiredMode.REQUIRED, example = "默认")
	private String groupName;

	/**
	 * 事件列表
	 */
	@Schema(description = "事件列表", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
	private List<MetaEventSim> events= new ArrayList<>();

}
