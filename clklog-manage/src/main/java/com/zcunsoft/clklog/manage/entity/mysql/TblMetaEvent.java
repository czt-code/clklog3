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

package com.zcunsoft.clklog.manage.entity.mysql;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

import org.springframework.util.StringUtils;

import com.alibaba.excel.util.BooleanUtils;
import com.zcunsoft.clklog.manage.commons.Constants;

import java.sql.Timestamp;

/**
 * 元事件数据
 */
@Entity(name = "tbl_meta_event")
@Data
public class TblMetaEvent {

	/**
	 * 元事件id
	 */
	@Id
	@Column(length = 36)
	private String metaEventId;

	/**
	 * 项目编码
	 */
	@Column(length = 40)
	private String projectName;

	/**
	 * 元事件名称
	 */
	@Column(length = 255)
	private String name;

	/**
	 * 元事件显示名称
	 */
	@Column(length = 255)
	private String displayName;

	/**
	 * 元事件状态
	 */
	@Column(length = 40)
	@Deprecated
	private String status = "启用";

	/**
	 * 元事件渠道
	 */
	private String channel;

	/**
	 * 触发时机
	 */
	private String triggerOpportunity;

	/**
	 * 元事件快照
	 */
	private String snapshots;

	/**
	 * 元事件标签
	 */
	private String tag;

	/**
	 * 元事件备注
	 */
	@Column(columnDefinition = "TEXT")
	private String remark;

	/**
	 * 是否接受
	 */
	private Boolean isAccept;

	/**
	 * 分组
	 */
	private String groupName = Constants.DEFAULT_GROUP_NAME;

	/**
	 * 排序
	 */
	private Integer orderNum;

	/**
	 * 创建人
	 */
	private String creator;

	/**
	 * 创建时间
	 */
	@Column
	private Timestamp createTime;

	/**
	 * 更新人
	 */
	private String updater;

	/**
	 * 更新时间
	 */
	@Column
	private Timestamp updateTime;

	/**
	 * 是否预置
	 */
	private Boolean isPreset = false;

	/**
	 * 是否显示
	 */
	private Boolean display = true;

	public void setName(String name) {
		this.name = name;
		this.isPreset = name.startsWith(Constants.PRESET_PREFIX);
		if (BooleanUtils.isTrue(this.isPreset)) {
			this.setGroupName(Constants.PRESET_GROUP_NAME);
		}
	}

	public void setGroupName(String groupName) {
		if (StringUtils.hasLength(groupName)) {
			// 非空非null才可赋值
			this.groupName = groupName;
		}
	}

}
