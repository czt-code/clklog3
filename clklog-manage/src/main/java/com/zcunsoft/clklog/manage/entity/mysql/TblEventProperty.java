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
import javax.persistence.IdClass;

import java.sql.Timestamp;

/**
 * 用户保存事件属性数据
 */
@Entity(name = "tbl_event_property")
@Data
@IdClass(EventPropertyId.class)
public class TblEventProperty {
	/**
	 * 元事件id
	 */
	@Id
	@Column(length = 36)
	private String metaEventId;

	/**
	 * 属性id
	 */
	@Id
	@Column(length = 36)
	private String propertyId;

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
	 * 事件属性id
	 */
	@Column(length = 36)
	private String id;

	/**
	 * 排序
	 */
	private Integer orderNum;

}
