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

import javax.persistence.Column;
import javax.persistence.Entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 地域对比.
 */
@Entity(name = "area_detail_bydate")
@Data
@EqualsAndHashCode(callSuper = true)
public class AreaDetailbycompare extends BaseDetailbydate {

	/**
	 * 对比浏览量.
	 */
	@Column
	Long comparePv;

	/**
	 * 对比访问次数.
	 */
	@Column
	Long compareVisitCount;

	/**
	 * 对比访客数.
	 */
	@Column
	Long compareUv;

	/**
	 * 对比新访客数.
	 */
	@Column
	Long compareNewUv;

	/**
	 * 对比IP数.
	 */
	@Column
	Long compareIpCount;

	/**
	 * 对比访问时长.
	 */
	@Column
	Long compareVisitTime;

	/**
	 * 对比跳出次数.
	 */
	@Column
	Long compareBounceCount;

	/**
	 * 对比国家.
	 */
	@Column
	String compareCountry;

	/**
	 * 对比省份.
	 */
	@Column
	String compareProvince;

}
