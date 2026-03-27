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

import com.zcunsoft.clklog.sysmgmt.dto.CommonIdDTO;
import com.zcunsoft.clklog.sysmgmt.dto.ListWithTotalCount;
import com.zcunsoft.clklog.sysmgmt.dto.RoleDTO;
import com.zcunsoft.clklog.sysmgmt.dto.RoleQueryDTO;
import com.zcunsoft.clklog.sysmgmt.models.request.RoleAddModel;
import com.zcunsoft.clklog.sysmgmt.models.request.RoleEditModel;
import com.zcunsoft.clklog.sysmgmt.models.request.RoleGetListModel;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;

import java.util.List;

/**
 * 角色管理服务接口.
 */
public interface IRoleService {
	/**
	 * 获取角色详情.
	 *
	 * @param roleId 角色ID
	 * @return 获取角色详情的响应
	 */
	ResponseBase<RoleDTO> get(String roleId);

	/**
	 * 添加角色.
	 *
	 * @param roleAddModel 角色信息
	 * @return 添加角色的响应
	 */
	ResponseBase<CommonIdDTO> add(RoleAddModel roleAddModel);

	/**
	 * 编辑角色.
	 *
	 * @param roleEditModel 角色信息
	 * @return 编辑角色的响应
	 */
	ResponseBase<Boolean> edit(RoleEditModel roleEditModel);

	/**
	 * 删除角色.
	 *
	 * @param roleId 角色ID
	 * @return 删除角色的响应
	 */
	ResponseBase<Boolean> delete(String roleId);

	/**
	 * 分页获取角色列表.
	 *
	 * @param queryReq 查询请求
	 * @return 分页获取角色列表的响应
	 */
	ResponseBase<ListWithTotalCount<RoleDTO>> getRolePageList(RoleQueryDTO queryReq);

	/**
	 * 获取角色列表.
	 *
	 * @param roleGetListModel 获取角色列表的请求
	 * @return 获取角色列表的响应
	 */
	ResponseBase<List<RoleDTO>> getRoleList(RoleGetListModel roleGetListModel);

	/**
	 * 获取指定用户的角色ID列表
	 *
	 * @param userId 用户ID
	 * @return 角色ID列表
	 */
	List<String> getRoleListByUserId(String userId);
}
