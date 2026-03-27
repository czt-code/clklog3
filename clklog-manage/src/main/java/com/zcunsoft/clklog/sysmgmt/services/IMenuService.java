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

package com.zcunsoft.clklog.sysmgmt.services;

import com.zcunsoft.clklog.sysmgmt.domains.VwMenuRole;
import com.zcunsoft.clklog.sysmgmt.dto.*;
import com.zcunsoft.clklog.sysmgmt.models.request.MenuAddModel;
import com.zcunsoft.clklog.sysmgmt.models.request.MenuEditModel;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;

import java.util.List;

/**
 * 菜单管理服务接口.
 */
public interface IMenuService {
	/**
	 * 获取菜单详情.
	 *
	 * @param menuId 菜单ID
	 * @return 获取菜单详情的响应
	 */
	ResponseBase<MenuDTO> get(String menuId);

	/**
	 * 添加菜单.
	 *
	 * @param menuAddModel 菜单信息
	 * @return 添加菜单的响应
	 */
	ResponseBase<CommonIdDTO> add(MenuAddModel menuAddModel);

	/**
	 * 编辑菜单.
	 *
	 * @param menuEditModel 菜单信息
	 * @return 编辑菜单的响应
	 */
	ResponseBase<Boolean> edit(MenuEditModel menuEditModel);

	/**
	 * 删除菜单.
	 *
	 * @param menuId 菜单ID
	 * @return 删除菜单的响应
	 */
	ResponseBase<Boolean> delete(String menuId);

	/**
	 * 分页获取菜单信息.
	 *
	 * @param queryReq 菜单查询请求
	 * @return 分页获取菜单信息的响应
	 */
	ResponseBase<ListWithTotalCount<MenuDTO>> getMenuPageList(MenuQueryDTO queryReq);

	/**
	 * 获取应用的菜单列表.
	 *
	 * @param appId 应用ID
	 * @return 获取应用的菜单列表的响应
	 */
	ResponseBase<List<MenuTree>> load(String appId);

	/**
	 * 通过应用ID和角色ID获取菜单角色信息.
	 *
	 * @param appId      应用ID
	 * @param roleIdList 角色ID列表
	 * @return 菜单角色信息列表
	 */
	List<VwMenuRole> getMenuPathListByAppIdAndRoleIds(String appId, List<String> roleIdList);

	/**
	 * 通过角色ID获取菜单角色信息.
	 *
	 * @param roleIdList 角色ID列表
	 * @return 菜单角色信息列表
	 */
	List<MenuDTO> getMenuPathListByRoleIds(List<String> roleIdList);
}
