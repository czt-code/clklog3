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

package com.zcunsoft.clklog.api.entity.ck;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

import java.sql.Timestamp;

/**
 * 用户事件属性数据
 * <p>
 * 视图，勿插入
 *
 */
//@Entity(name = "log_user_property")
@Entity(name = "v_log_user_property")
@Data
public class LogUserProperty {

//	@Id
//	@Column
//	private String id;

	/**
	 * 项目编码
	 */
	@Column
	private String projectName;

	/**
	 * 属性id
	 */
	@Id
	@Column
	private String propertyId;

	/**
	 * 属性标识
	 */
	private String propertyName;

	/**
	 * 属性显示名称
	 */
	private String propertyDisplayName;

//	/**
//	 * 属性类型
//	 */
//	private String propertyType;

	/**
	 * 属性数据类型
	 */
	private String propertyDataType;

	/**
	 * 数据精度
	 */
	private Integer propertyPrecisions;

	/**
	 * 属性标签
	 */
	private String propertyTag;

	/**
	 * 属性分组
	 */
	private String propertyGroupName;

//	/**
//	 * 属性状态
//	 */
//	private String propertyStatus;

	/**
	 * 属性排序
	 */
	private Integer propertyOrderNum;

//	/**
//	 * 备注
//	 */
//	@Column
//	private String remark;

	/**
	 * 更新时间
	 */
	@Column
	private Timestamp updateTime;

	/**
	 * 是否展示
	 */
	private Boolean display;

}
