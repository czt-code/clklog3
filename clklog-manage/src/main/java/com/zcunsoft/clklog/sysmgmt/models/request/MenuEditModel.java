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

package com.zcunsoft.clklog.sysmgmt.models.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 编辑菜单的请求
 */
@Schema(description = "编辑菜单的请求")
@Data
public class MenuEditModel {
	/**
	 * 菜单ID
	 */
	@Schema(description = "菜单ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String menuId;

	/**
	 * 菜单名称
	 */
	@Schema(description = "菜单名称", example = "菜单")
	private String name;

	/**
	 * 应用ID
	 */
	@Schema(description = "应用ID", example = "1")
	private String appId;

	/**
	 * 组件
	 */
	@Schema(description = "组件", example = "component")
	private String component;

	/**
	 * 组件URI
	 */
	@Schema(description = "组件URI", example = "/component")
	private String componentUri;

	/**
	 * 图标
	 */
	@Schema(description = "图标", example = "homepage")
	private String icon;

	/**
	 * 父菜单ID
	 */
	@Schema(description = "父菜单ID", example = "1")
	private String parentMenuId;

	/**
	 * 路径
	 */
	@Schema(description = "路径", example = "/path")
	private String path;

	/**
	 * 是否隐藏
	 */
	@Schema(description = "是否隐藏", example = "false")
	private boolean hidden;

	/**
	 * 角色
	 */
	@Schema(description = "角色", example = "[\"admin\"]")
	private List<String> roles = new ArrayList<String>();

	/**
	 * 排序号
	 */
	@Schema(description = "排序号", example = "1")
	private int orderNumber;

	/**
	 * 权限标识
	 */
	@Schema(description = "权限标识", example = "system:user:list")
	private String perms;

	/**
	 * 是否外部链接
	 */
	@Schema(description = "是否外部链接")
    private boolean externalLink = false;
}
