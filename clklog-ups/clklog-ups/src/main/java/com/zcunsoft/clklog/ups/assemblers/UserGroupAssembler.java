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
import com.zcunsoft.clklog.ups.domains.UserGroup;
import com.zcunsoft.clklog.ups.dto.UserGroupDTO;

import java.util.ArrayList;
import java.util.List;

public class UserGroupAssembler {
	private String currentUserId;

	public UserGroupAssembler() {
	}

	public UserGroupAssembler(String currentUserId) {
		this.currentUserId = currentUserId;
	}

	public UserGroupDTO toDTO(UserGroup label) {
		UserGroupDTO dto = new UserGroupDTO();
		dto.setId(label.getId());
		dto.setName(label.getName());
		dto.setProjectName(label.getProjectName());
		dto.setTableName(label.getTableName());
		dto.setDisplayName(label.getDisplayName());
		dto.setStatus(label.getStatus());
		dto.setUpdateType(label.getUpdateType());
		dto.setFrequency(label.getFrequency());
		dto.setFrequencyValue(label.getFrequencyValue());
		dto.setFrequencyTime(label.getFrequencyTime());
		dto.setReturnUserLimitSetting(label.getReturnUserLimitSetting());
		dto.setMatchUserCount(label.getMatchUserCount());
		dto.setLastExecuteStartTime(label.getLastExecuteStartTime());
		dto.setLastExecuteEndTime(label.getLastExecuteEndTime());
		dto.setLastExecuteStatus(label.getLastExecuteStatus());
		dto.setCreateType(label.getCreateType());
		dto.setFormula(label.getFormula());
		dto.setUpdateTime(label.getUpdateTime());
		dto.setCreateTime(label.getCreateTime());
		dto.setCreateBy(label.getCreateBy());
		dto.setDescription(label.getDescription());
		dto.setValueType("String");
		dto.setCreator(StringUtils.equals(currentUserId, label.getCreateBy()));
		return dto;
	}

	public List<UserGroupDTO> toDTOList(List<UserGroup> list) {
		final List<UserGroupDTO> dtolList = new ArrayList<UserGroupDTO>(list.size());
		for (UserGroup app : list) {
			dtolList.add(toDTO(app));
		}
		return dtolList;
	}

}
