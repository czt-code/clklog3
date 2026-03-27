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
package com.zcunsoft.clklog.manage.models.eventproperty;

import com.zcunsoft.clklog.manage.entity.mysql.TblNormalProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 事件属性扩展
 */
@Data
public class EventPropertyExtend {

	/**
	 * 事件ID
	 */
	@Schema(description = "事件ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "eb029af8-0e24-47d4-b992-3b5284ce4fc8")
	private String metaEventId;

	/**
	 * 基本属性ID
	 */
	@Schema(description = "基本属性ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "eb029af8-0e24-47d4-b992-3b5284ce4fc8")
	private String propertyId;

	/**
	 * 属性名称
	 */
	@Schema(description = "属性名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "test")
	private String name;

	/**
	 * 属性显示名称
	 */
	@Schema(description = "属性显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
	private String displayName;

	/**
	 * 属性状态
	 */
	@Schema(description = "属性状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "启用/禁用")
	private String status;

	/**
	 * 属性类型
	 */
	@Schema(description = "属性类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "事件/用户")
	private String type;

	/**
	 * 数据类型
	 */
	@Schema(description = "数据类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "string/int/datetime/json")
	private String dataType;

	/**
	 * 精度
	 */
	@Schema(description = "精度", requiredMode = Schema.RequiredMode.REQUIRED, example = "0/1/2/3")
	private int precisions;

	/**
	 * 标签
	 */
	@Schema(description = "标签", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String tag;

	/**
	 * 备注
	 */
	@Schema(description = "备注", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "test")
	private String remark;

	/**
	 * 分组
	 */
	@Schema(description = "分组", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "test")
	private String groupName;

	public static EventPropertyExtend mapFrom(TblNormalProperty domainProperty) {
		EventPropertyExtend eventPropertyExtend = new EventPropertyExtend();
		eventPropertyExtend.setDataType(domainProperty.getDataType());
		eventPropertyExtend.setDisplayName(domainProperty.getDisplayName());
//		eventPropertyExtend.setMetaEventId(domainProperty.getMetaEventId());
		eventPropertyExtend.setName(domainProperty.getName());
		eventPropertyExtend.setPrecisions(domainProperty.getPrecisions());
		eventPropertyExtend.setPropertyId(domainProperty.getNormalPropertyId());
		eventPropertyExtend.setRemark(domainProperty.getRemark());
		eventPropertyExtend.setStatus(domainProperty.getStatus());
		eventPropertyExtend.setTag(domainProperty.getTag());
		eventPropertyExtend.setType(domainProperty.getType());
		eventPropertyExtend.setGroupName(domainProperty.getGroupName());
		return eventPropertyExtend;
	}

	public static EventPropertyExtend mapFrom(EventPropertyExtendInterface eventPropertyInterface) {
		EventPropertyExtend eventPropertyExtend = new EventPropertyExtend();
		eventPropertyExtend.setDataType(eventPropertyInterface.getDataType());
		eventPropertyExtend.setDisplayName(eventPropertyInterface.getDisplayName());
		eventPropertyExtend.setMetaEventId(eventPropertyInterface.getMetaEventId());
		eventPropertyExtend.setName(eventPropertyInterface.getName());
		eventPropertyExtend.setPrecisions(eventPropertyInterface.getPrecisions());
		eventPropertyExtend.setPropertyId(eventPropertyInterface.getPropertyId());
		eventPropertyExtend.setRemark(eventPropertyInterface.getRemark());
		eventPropertyExtend.setStatus(eventPropertyInterface.getStatus());
		eventPropertyExtend.setTag(eventPropertyInterface.getTag());
		eventPropertyExtend.setType(eventPropertyInterface.getType());
		eventPropertyExtend.setGroupName(eventPropertyInterface.getGroupName());
		return eventPropertyExtend;
	}

}
