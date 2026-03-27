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

package com.zcunsoft.clklog.ups.services;

import com.zcunsoft.clklog.ups.domains.UserGroup;
import com.zcunsoft.clklog.ups.dto.CommonIdDTO;
import com.zcunsoft.clklog.ups.dto.ListWithTotalCount;
import com.zcunsoft.clklog.ups.dto.UserGroupDTO;
import com.zcunsoft.clklog.ups.models.request.*;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;

import java.util.List;
import java.util.Set;

public interface IUserGroupService {

	ResponseBase<UserGroupDTO> get(String id,String userId);

	ResponseBase<CommonIdDTO> add(UserGroupAddModel model);

	ResponseBase<Boolean> edit(UserGroupEditModel model);

	ResponseBase<Boolean> checkNameExist(UserTagCheckModel model);

	ResponseBase<Boolean> status(UserTagStatusModel model);

	ResponseBase<Boolean> tagRunStatus(UserTagRunStatusModel model);

	ResponseBase<Boolean> jobFlag(String id,Integer jobFlag);

	ResponseBase<Boolean> delete(String id);

	ResponseBase<ListWithTotalCount<UserGroupDTO>> getPageList(UserGroupQueryModel queryReq);

	List<UserGroup> loadRpcJobAddData();

	List<UserGroup> loadRpcJobDeleteData();

	List<UserGroup> getGroupListByTableNameSet(Set<String> tableNames, String projectName);
}
