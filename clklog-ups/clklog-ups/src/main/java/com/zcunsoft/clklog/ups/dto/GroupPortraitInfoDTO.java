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

package com.zcunsoft.clklog.ups.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.sql.Timestamp;

/**
 * 群画像信息定义对象
 */
public class GroupPortraitInfoDTO {
	@Schema(description = "ID主键", example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String id;

	@Schema(description = "名称", example = "")
	private String name;

	@Schema(description = "计算规则JSON", example = "{}")
	private String formula;

	@Schema(description = "类型", example = "用户Vip")
	private String type;

	@Schema(description = "排序", example = "1")
	private Integer orderNo;

	@Schema(description = "创建时间", example = "")
	private Timestamp createTime;

	public GroupPortraitInfoDTO() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getFormula() {
		return formula;
	}

	public void setFormula(String formula) {
		this.formula = formula;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Integer getOrderNo() {
		return orderNo;
	}

	public void setOrderNo(Integer orderNo) {
		this.orderNo = orderNo;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}
}
