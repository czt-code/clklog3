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

package com.zcunsoft.clklog.api.entity.clickhouse;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;

import lombok.Data;

/**
 * App崩溃详情表.
 */
@Entity(name = "crashed_detail_bydate")
@Data
//@EqualsAndHashCode(callSuper = true)
public class CrashedDetailBydate {

	/**
	 * 统计日期.
	 */
	@Id
	@Column
	Timestamp statDate;

	/**
	 * 渠道.
	 */
	@Id
	@Column
	String lib;

	/**
	 * 项目编码.
	 */
	@Id
	@Column
	String projectName;

	/**
	 * App版本.
	 */
	@Column
	String appVersion;

	/**
	 * 访问次数
	 */
	@Column
	Long visitCount;

	/**
	 * 总崩溃数
	 */
	@Column
	Long crashedCount;

	/**
	 * 访客数.
	 */
	@Column
	Long uv;

	/**
	 * 崩溃访客数
	 */
	@Column
	Long crashedUv;

	/**
	 * IP数.
	 */
	@Column
	Long ipCount;

	/**
	 * 总设备类型数
	 */
	@Column
	Long modelCount;

	/**
	 * 更新时间.
	 */
	@Column
	Timestamp updateTime;

	/**
	 * 周数
	 */
	@Column
	String dimension;

	/**
	 * 型号
	 */
	@Column
	String model;

}
