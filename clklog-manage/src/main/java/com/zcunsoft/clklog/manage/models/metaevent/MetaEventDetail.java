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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.zcunsoft.clklog.manage.entity.mysql.TblMetaEvent;
import com.zcunsoft.clklog.manage.models.eventproperty.EventPropertyExtend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 元事件信息
 */
@Data
public class MetaEventDetail {

	/**
	 * 事件ID
	 */
	@Schema(description = "事件ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "eb029af8-0e24-47d4-b992-3b5284ce4fc8")
	private String metaEventId;

	/**
	 * 项目编码
	 */
	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "clklog")
	private String projectName;

	/**
	 * 事件名称
	 */
	@Schema(description = "事件名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "login")
	private String name;

	/**
	 * 事件显示名称
	 */
	@Schema(description = "事件显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "登录")
	private String displayName;

	/**
	 * 事件状态
	 */
	@Schema(description = "事件状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "启用/禁用")
	@Deprecated
	private String status;

	/**
	 * 事件渠道
	 */
	@Schema(description = "事件渠道", requiredMode = Schema.RequiredMode.REQUIRED, example = "Android/iOS等")
	private String channel;

	/**
	 * 事件触发时机
	 */
	@Schema(description = "事件触发时机", requiredMode = Schema.RequiredMode.REQUIRED, example = "点击")
	private String triggerOpportunity;

	/**
	 * 事件快照
	 */
	@Schema(description = "事件快照", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String snapshots;

	/**
	 * 事件标签
	 */
	@Schema(description = "事件标签", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private List<String> tag;

	/**
	 * 事件备注
	 */
	@Schema(description = "事件备注", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String remark;

	/**
	 * 是否接受
	 */
	@Schema(description = "是否接受", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean isAccept;

	/**
	 * 事件分组
	 */
	@Schema(description = "事件分组", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String groupName;

	/**
	 * 事件序号
	 */
	@Schema(description = "事件序号", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1")
	private Integer orderNum;

	/**
	 * 关联属性列表
	 */
	@Schema(description = "关联属性列表", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private List<EventPropertyExtend> eventPropertyExtendList;

	/**
	 * 公共属性列表
	 */
	@Schema(description = "公共属性列表", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private List<EventPropertyExtend> commonProperyList = new ArrayList<>();

	/**
	 * 通用预置属性列表
	 */
	@Schema(description = "通用预置属性列表", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private List<EventPropertyExtend> commonPresetProperyList= new ArrayList<>();

	/**
	 * display
	 */
	@Schema(description = "是否显示", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean display;

	public static MetaEventDetail mapFrom(TblMetaEvent tblMetaEvent) {
		if (tblMetaEvent == null) {
			return null;
		}
		MetaEventDetail metaEventDetail = new MetaEventDetail();
		metaEventDetail.setMetaEventId(tblMetaEvent.getMetaEventId());
		metaEventDetail.setProjectName(tblMetaEvent.getProjectName());
		metaEventDetail.setName(tblMetaEvent.getName());
		metaEventDetail.setDisplayName(tblMetaEvent.getDisplayName());
		metaEventDetail.setStatus(tblMetaEvent.getStatus());
		metaEventDetail.setDisplay(tblMetaEvent.getDisplay());
		metaEventDetail.setChannel(tblMetaEvent.getChannel());
		metaEventDetail.setTriggerOpportunity(tblMetaEvent.getTriggerOpportunity());
		metaEventDetail.setSnapshots(tblMetaEvent.getSnapshots());
		metaEventDetail.setTag(
				StringUtils.isEmpty(tblMetaEvent.getTag()) ? null : Arrays.asList(tblMetaEvent.getTag().split(",")));
		metaEventDetail.setRemark(tblMetaEvent.getRemark());
		metaEventDetail.setGroupName(tblMetaEvent.getGroupName());
		metaEventDetail.setIsAccept(tblMetaEvent.getIsAccept());
		metaEventDetail.setOrderNum(tblMetaEvent.getOrderNum());
		return metaEventDetail;
	}

}
