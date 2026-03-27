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

import com.zcunsoft.clklog.sysmgmt.domains.Application;
import com.zcunsoft.clklog.sysmgmt.dto.AppDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * App装配工具
 */
public class AppAssembler {
	public AppDTO toAppDTO(Application app) {
		AppDTO appDto = new AppDTO();
		appDto.setAppId(app.getAppId());
		appDto.setAppName(app.getAppName());
		appDto.setUri(app.getUri());
		appDto.setCreatetime(app.getCreatetime());
		appDto.setModifytime(app.getModifytime());
		return appDto;
	}

	public List<AppDTO> toDTOList(List<Application> activities) {
		final List<AppDTO> dtolList = new ArrayList<AppDTO>(activities.size());
		for (Application app : activities) {
			dtolList.add(toAppDTO(app));
		}
		return dtolList;
	}
}
