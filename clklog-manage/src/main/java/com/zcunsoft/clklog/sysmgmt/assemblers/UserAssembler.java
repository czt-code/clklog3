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

import com.zcunsoft.clklog.sysmgmt.domains.User;
import com.zcunsoft.clklog.sysmgmt.dto.UserDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * User装配工具
 */
public class UserAssembler {
	public UserDTO toUserDTO(User user) {
		UserDTO userDto = new UserDTO();
		userDto.setDisplayName(user.getDisplayName());
		userDto.setUserId(user.getUserId());
		userDto.setUserName(user.getUserName());
		userDto.setCreateuser(user.getCreateuser());
		userDto.setCreatetime(user.getCreatetime());
		userDto.setModifyuser(user.getModifyuser());
		userDto.setModifytime(user.getModifytime());
		userDto.setLastlogintime(user.getLastlogintime());
		return userDto;
	}

	public List<UserDTO> toDTOList(List<User> activities) {
		final List<UserDTO> dtolList = new ArrayList<UserDTO>(activities.size());
		for (User user : activities) {
			dtolList.add(toUserDTO(user));
		}
		return dtolList;
	}
}
