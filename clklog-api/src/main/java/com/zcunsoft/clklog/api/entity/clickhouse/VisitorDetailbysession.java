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

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.sql.Timestamp;

/**
 * 用户详细信息访问表.
 */
@Entity(name = "visitor_detail_bysession")
@Data
public class VisitorDetailbysession {

	/**
	 * 统计日期.
	 */
	@Id
    @Column
    Timestamp statDate;

	/**
	 * 项目编码.
	 */
	@Id
    @Column
    String projectName;

	/**
	 * 用户ID.
	 */
	@Column
    String distinctId;

	/**
	 * 会话ID.
	 */
	@Column
    String eventSessionId;

	/**
	 *  首次访问时间
	 */
	@Column
	Timestamp firstTime;

	/**
	 * 最近访问时间.
	 */
	@Column
	Timestamp latestTime;

	/**
	 * 访问时长
	 */
	@Column
	Long visitTime = 0L;

	/**
	 * 客户端IP.
	 */
	@Column
    String clientIp;

	/**
	 * 更新时间.
	 */
	@Column
	Timestamp updateTime;

	/**
	 * 浏览量.
	 */
	@Column
	Long pv = 0L;

	/**
	 * 访问次数.
	 */
	@Column
	Long visitCount = 0L;

	/**
	 * 省份
	 */
	@Column
	String country;

	/**
	 * 省份
	 */
	@Column
	String province;

	/**
	 * 来源网站
	 */
	@Column
	String sourcesite;

	/**
	 * 搜索词.
	 */
	@Column
	String searchword;
}
