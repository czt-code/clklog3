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

package com.zcunsoft.clklog.ups.domains;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

/**
 * 群画像信息
 * 多对一
 */
@Entity(name = "user_group_portrait_info")
public class UserGroupPortraitInfo extends BaseEntity {
	/**
	 * 名称
	 */
	private String name;
//	/**
//	 * 关联群画像ID
//	 */
//	private String portraitId;
	/**
	 * 类型
	 */
	private String type;
	/**
	 * 排序
	 */
	private Integer orderNo;
	/**计算规则 json */
	private String formula;
	/** 1已删除 0未删除 */
	private Integer delFlag;

	@ManyToOne
	@JoinColumn(name = "portraitId")
	private UserGroupPortrait groupPortrait;
	
	public UserGroupPortraitInfo(){
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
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

	public String getFormula() {
		return formula;
	}

	public void setFormula(String formula) {
		this.formula = formula;
	}

//	public String getPortraitId() {
//		return portraitId;
//	}
//
//	public void setPortraitId(String portraitId) {
//		this.portraitId = portraitId;
//	}

	public Integer getDelFlag() {
		return delFlag;
	}

	public void setDelFlag(Integer delFlag) {
		this.delFlag = delFlag;
	}

	public UserGroupPortrait getGroupPortrait() {
		return groupPortrait;
	}

	public void setGroupPortrait(UserGroupPortrait groupPortrait) {
		this.groupPortrait = groupPortrait;
	}
}
