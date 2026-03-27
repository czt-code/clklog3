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

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.DiscriminatorColumn;
import javax.persistence.DiscriminatorType;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 崩溃日志
 *
 */
@Entity(name = "log_analysis")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "event", discriminatorType = DiscriminatorType.STRING)
@Data
public class LogAnalysis {

	/**
	 * 用户ID
	 */
	@Id
	private String distinctId;

	/**
	 * 渠道
	 */
	private String lib;

	/**
	 * 日志时间
	 */
	private Timestamp logTime;

	/**
	 * 项目编码
	 */
	private String projectName;

	/**
	 * 统计日期
	 */
	private String statDate;

	/**
	 * 统计时刻
	 */
	private String statHour;

}
