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

import com.zcunsoft.clklog.sysmgmt.domains.OperRecords;
import com.zcunsoft.clklog.sysmgmt.dto.OperRecordDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * OperRecord装配工具
 */
public class OperRecordAssembler {
	public OperRecordDTO toOperRecordDTO(OperRecords operRecord) {

		OperRecordDTO operRecordDto = new OperRecordDTO();
		operRecordDto.setAction(operRecord.getAction());
		operRecordDto.setUser(operRecord.getUser());
		operRecordDto.setId(operRecord.getId());
		operRecordDto.setOpertime(operRecord.getOpertime());
		return operRecordDto;
	}

	public List<OperRecordDTO> toOperRecordDTOList(List<OperRecords> activities) {
		final List<OperRecordDTO> dtolList = new ArrayList<OperRecordDTO>(activities.size());
		for (OperRecords operRecord : activities) {
			dtolList.add(toOperRecordDTO(operRecord));
		}
		return dtolList;
	}
}
