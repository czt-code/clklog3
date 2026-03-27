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

import java.sql.Timestamp;


/**
 * 用户菜单信息
 */
@Data
public class VwUserMenu {

	/**
	 * 记录ID.
	 */
	private String id;

	/**
	 * 用户ID.
	 */
	private String userId;

	/**
	 * 项目编码.
	 */
	private String projectName;

	/**
	 * 菜单ID.
	 */
	private String menuId;

	/**
	 * 父菜单ID.
	 */
	private String parentMenuId;

	/**
	 * 菜单名.
	 */
	private String name;

	/**
	 * 菜单路径.
	 */
	private String path;

	/**
	 * 菜单组件名.
	 */
	private String component = "";

	/**
	 * 菜单组件地址.
	 */
	private String componentUri = "";

	/**
	 * 菜单图标.
	 */
	private String icon = "";

	/**
	 * 排序号.
	 */
	private int orderNumber;

	/**
	 * 是否隐藏.
	 */
	private boolean hidden;

	/**
	 * 应用ID.
	 */
	private String appId;

	/**
	 * 菜单路径.
	 */
	private String menuPath;

	/**
	 * 权限.
	 */
	private String perms;

	/**
	 * 创建时间.
	 */
	private Timestamp createtime;

	/**
	 * 修改时间.
	 */
	private Timestamp modifytime;
}
