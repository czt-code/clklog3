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

package com.zcunsoft.clklog.sysmgmt.assemblers;

import com.zcunsoft.clklog.sysmgmt.domains.Role;
import com.zcunsoft.clklog.sysmgmt.dto.RoleDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * Role装配工具
 */
public class RoleAssembler {
	public RoleDTO toRoleDTO(Role role) {
		RoleDTO roleDto = new RoleDTO();
		roleDto.setRoleId(role.getRoleId());
		roleDto.setRoleName(role.getRoleName());
		roleDto.setDisplayName(role.getDisplayName());
		roleDto.setOrderNumber(role.getOrderNumber());
		roleDto.setCreatetime(role.getCreatetime());
		roleDto.setModifytime(role.getModifytime());
		return roleDto;
	}

	public List<RoleDTO> toDTOList(List<Role> activities) {
		final List<RoleDTO> dtolList = new ArrayList<RoleDTO>(activities.size());
		for (Role role : activities) {
			dtolList.add(toRoleDTO(role));
		}
		return dtolList;
	}
}
