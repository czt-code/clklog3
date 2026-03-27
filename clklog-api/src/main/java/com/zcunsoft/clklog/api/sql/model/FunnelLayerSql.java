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

package com.zcunsoft.clklog.api.sql.model;

import com.zcunsoft.clklog.sql.builder.models.SelectColumn;

import lombok.Getter;
import lombok.Setter;

/**
 * 漏斗层sql
 */
@Getter
@Setter
public class FunnelLayerSql {

	/**
	 * select语句
	 */
	private String selectSql;

	/**
	 * 别名
	 */
	private String alias;

	/**
	 * 事件名称
	 */
	private String eventName;

	/**
	 * 选择字段集合（包含统计/维度/关联字段）
	 */
	private SelectColumn[] selectColumns;

	/**
	 * 统计字段
	 */
	private SelectColumn measureColumn;

	/**
	 * 维度字段
	 */
	private SelectColumn[] groupColumns;

	/**
	 * 关联字段
	 */
	private SelectColumn relevanceColumn;

}
