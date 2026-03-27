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
import com.zcunsoft.clklog.ups.domains.UserTag;
import com.zcunsoft.clklog.ups.dto.UserTagDTO;

import java.util.ArrayList;
import java.util.List;

public class UserTagAssembler {

	private String currentUserId;

	public UserTagAssembler() {
	}

	public UserTagAssembler(String currentUserId) {
		this.currentUserId = currentUserId;
	}

	public UserTagDTO toDTO(UserTag label) {
		UserTagDTO dto = new UserTagDTO();
		dto.setId(label.getId());
		dto.setProjectName(label.getProjectName());
		dto.setName(label.getName());
		dto.setDisplayName(label.getDisplayName());
		dto.setTableName(label.getTableName());
		dto.setCategoryId(label.getCategoryId());
		dto.setValueType(label.getValueType());
		dto.setTagValue(label.getTagValue());
		dto.setStatus(label.getStatus());
		dto.setUpdateType(label.getUpdateType());
		dto.setFrequency(label.getFrequency());
		dto.setFrequencyValue(label.getFrequencyValue());
		dto.setFrequencyTime(label.getFrequencyTime());
		dto.setMatchUserCount(label.getMatchUserCount());
		dto.setLastExecuteStartTime(label.getLastExecuteStartTime());
		dto.setLastExecuteEndTime(label.getLastExecuteEndTime());
		dto.setLastExecuteStatus(label.getLastExecuteStatus());
		dto.setCreateType(label.getCreateType());
		dto.setFormula(label.getFormula());
		dto.setUpdateTime(label.getUpdateTime());
		dto.setCreateBy(label.getCreateBy());
		dto.setCreateTime(label.getCreateTime());
		dto.setDescription(label.getDescription());
		dto.setProjectName(label.getProjectName());
		dto.setCreator(StringUtils.equals(currentUserId, label.getCreateBy()));
		return dto;
	}

	public List<UserTagDTO> toDTOList(List<UserTag> list) {
		final List<UserTagDTO> dtolList = new ArrayList<UserTagDTO>(list.size());
		for (UserTag app : list) {
			dtolList.add(toDTO(app));
		}
		return dtolList;
	}

}
