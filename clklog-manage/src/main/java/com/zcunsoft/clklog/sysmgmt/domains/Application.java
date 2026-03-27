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

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotEmpty;
import java.sql.Timestamp;

/**
 * 应用实体表.
 */
@Entity
@Table(name = "sys_app")
@Data
public class Application {
	/**
	 * 应用ID.
	 */
	@Id
	@Column(length = 36)
	private String appId;

	/**
	 * 应用明.
	 */
	@NotEmpty(message = "应用名不能为空")
	private String appName;

	/**
	 * 应用地址.
	 */
	@NotEmpty(message = "Uri不能为空")
	private String uri;


	/**
	 * 创建时间.
	 */
	@Column(columnDefinition = "DATETIME(3) NOT NULL")
	private Timestamp createtime;


	/**
	 * 修改时间.
	 */
	@Column(columnDefinition = "DATETIME(3)")
	private Timestamp modifytime;

}
