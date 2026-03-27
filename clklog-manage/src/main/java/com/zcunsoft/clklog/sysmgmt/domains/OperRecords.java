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

package com.zcunsoft.clklog.sysmgmt.domains;

import lombok.Data;

import javax.persistence.*;
import java.sql.Timestamp;

/**
 * 操作记录实体表.
 */
@Entity
@Table(name = "sys_operrecord")
@Data
public class OperRecords {

	/**
	 * 记录ID.
	 */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	/**
	 * 操作时间.
	 */
	private Timestamp opertime;

	/**
	 * 操作者.
	 */
	private String user;

	/**
	 * 行为.
	 */
	@Column(name = "action", length = 4000)
	private String action;
}
