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

import com.zcunsoft.clklog.common.utils.StringUtils;
import com.zcunsoft.clklog.ups.domains.UserGroupPortrait;
import com.zcunsoft.clklog.ups.dto.GroupPortraitDTO;

import java.util.ArrayList;
import java.util.List;

public class GroupPortraitAssembler {
	private String currentUserId;

	public GroupPortraitAssembler() {
	}
	public GroupPortraitAssembler(String currentUserId) {
		this.currentUserId = currentUserId;
	}

	public GroupPortraitDTO toDTO(UserGroupPortrait label) {
		GroupPortraitDTO dto = new GroupPortraitDTO();
		dto.setId(label.getId());
		dto.setName(label.getName());
		dto.setTableName(label.getTableName());
		dto.setDisplayName(label.getDisplayName());
		dto.setCreateType(label.getCreateType());
		dto.setFormula(label.getFormula());
		dto.setCreateTime(label.getCreateTime());
		dto.setUpdateTime(label.getUpdateTime());
		dto.setCreateBy(label.getCreateBy());
		dto.setCreator(StringUtils.equals(currentUserId, label.getCreateBy()));
		dto.setUpdateType(label.getUpdateType());
		dto.setFrequency(label.getFrequency());
		dto.setFrequencyValue(label.getFrequencyValue());
		dto.setFrequencyTime(label.getFrequencyTime());
		dto.setReturnUserLimitSetting(label.getReturnUserLimitSetting());
		dto.setMatchUserJson(label.getMatchUserJson());
		dto.setLastExecuteStartTime(label.getLastExecuteStartTime());
		dto.setLastExecuteEndTime(label.getLastExecuteEndTime());
		dto.setLastExecuteStatus(label.getLastExecuteStatus());
		dto.setProjectName(label.getProjectName());
		return dto;
	}

	public List<GroupPortraitDTO> toDTOList(List<UserGroupPortrait> list) {
		final List<GroupPortraitDTO> dtolList = new ArrayList<GroupPortraitDTO>(list.size());
		for (UserGroupPortrait app : list) {
			dtolList.add(toDTO(app));
		}
		return dtolList;
	}

}
