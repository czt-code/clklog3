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

package com.zcunsoft.clklog.ups.assemblers;

import com.zcunsoft.clklog.ups.domains.UserGroupPortraitInfo;
import com.zcunsoft.clklog.ups.dto.GroupPortraitInfoDTO;

import java.util.ArrayList;
import java.util.List;

public class GroupPortraitInfoAssembler {
	public GroupPortraitInfoDTO toDTO(UserGroupPortraitInfo label) {
		GroupPortraitInfoDTO dto = new GroupPortraitInfoDTO();
		dto.setId(label.getId());
		dto.setName(label.getName());
		dto.setType(label.getType());
		dto.setFormula(label.getFormula());
		dto.setOrderNo(label.getOrderNo());
		dto.setCreateTime(label.getCreateTime());
		return dto;
	}

	public List<GroupPortraitInfoDTO> toDTOList(List<UserGroupPortraitInfo> list) {
		final List<GroupPortraitInfoDTO> dtolList = new ArrayList<GroupPortraitInfoDTO>(list.size());
		for (UserGroupPortraitInfo app : list) {
			dtolList.add(toDTO(app));
		}
		return dtolList;
	}

}
