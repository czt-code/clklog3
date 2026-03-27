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

package com.zcunsoft.clklog.sysmgmt.dto;

import java.util.ArrayList;
import java.util.List;

import com.zcunsoft.clklog.sysmgmt.domains.Menu;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 菜单视图类
 */
@Schema(description = "菜单视图类")
@Data
@NoArgsConstructor
public class MenuDTO {
	/**
	 * 菜单ID
	 */
	@Schema(description = "菜单ID", example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String menuId;

	/**
	 * 父菜单ID
	 */
	@Schema(description = "父菜单ID", example = "72754fa3-040a-4177-8edb-2a2df81b7847")
	private String parentMenuId;

	/**
	 * 菜单名称
	 */
	@Schema(description = "菜单名称", example = "user")
	private String name;

	/**
	 * 菜单路径
	 */
	@Schema(description = "菜单路径", example = "user")
	private String path;

	/**
	 * 菜单路径
	 */
	@Schema(description = "菜单路径", example = "/72754fa3-040a-4177-8edb-2a2df81b7847/72754fa3-040a-4177-8edb-2a2df81b7848")
	private String menuPath;

	/**
	 * 地址路径
	 */
	@Schema(description = "地址路径", example = "/user/user")
	private String uriPath;

	/**
	 * 组件
	 */
	@Schema(description = "组件", example = "user")
	private String component = "";

	/**
	 * 组件URI
	 */
	@Schema(description = "组件URI", example = "/auth-manage/user")
	private String componentUri = "";

	/**
	 * 图标
	 */
	@Schema(description = "图标", example = "homepage")
	private String icon = "";

	/**
	 * 是否隐藏
	 */
	@Schema(description = "是否隐藏", example = "false")
	private boolean hidden;

	/**
	 * 角色
	 */
	@Schema(description = "角色")
	private List<String> roles = new ArrayList<String>();

	/**
	 * 排序编号
	 */
	@Schema(description = "排序编号", example = "1")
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

	/**
	 * 领域构造器
	 *
	 * @param menu 领域实体
	 */
	public MenuDTO(Menu menu) {
		this.setMenuId(menu.getMenuId());
		this.setName(menu.getName());
		this.setPath(menu.getPath());
		this.setParentMenuId(menu.getParentMenuId());
		this.setMenuPath(menu.getMenuPath());
		this.setUriPath(menu.getUriPath());
		this.setComponent(menu.getComponent());
		this.setComponentUri(menu.getComponentUri());
		this.setIcon(menu.getIcon());
		this.setHidden(menu.isHidden());
		this.setOrderNumber(menu.getOrderNumber());
		this.setExternalLink(menu.isExternalLink());
	}

}
