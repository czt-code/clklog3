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

import java.util.List;

import com.zcunsoft.clklog.ups.domains.UserGroupPortrait;
import com.zcunsoft.clklog.ups.domains.UserGroupPortraitInfo;
import com.zcunsoft.clklog.ups.dto.CommonIdDTO;
import com.zcunsoft.clklog.ups.dto.GroupPortraitDTO;
import com.zcunsoft.clklog.ups.dto.GroupPortraitInfoDTO;
import com.zcunsoft.clklog.ups.dto.ListWithTotalCount;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitAddModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitEditModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitInfoAddModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitInfoEditModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitQueryModel;
import com.zcunsoft.clklog.ups.models.request.UserGroupPortraitUpdateModel;
import com.zcunsoft.clklog.ups.models.request.UserTagRunStatusModel;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;

public interface IUserGroupPortraitService {

	ResponseBase<String> copy(String portraitId,String name);

	ResponseBase<CommonIdDTO> add(UserGroupPortraitAddModel model);

	ResponseBase<Boolean> update(UserGroupPortraitUpdateModel model);

	ResponseBase<Boolean> delete(String id);

	ResponseBase<Boolean> editUpdateType(UserGroupPortraitEditModel model);

	ResponseBase<GroupPortraitDTO> get(String id,String userId);

	ResponseBase<ListWithTotalCount<GroupPortraitDTO>> getPageList(UserGroupPortraitQueryModel queryReq);

	ResponseBase<CommonIdDTO> addInfo(UserGroupPortraitInfoAddModel model);

	ResponseBase<Boolean> editInfo(UserGroupPortraitInfoEditModel model);

	ResponseBase<Boolean> deleteInfo(String id);

	UserGroupPortraitInfo getInfo(String id);

	ResponseBase<List<GroupPortraitInfoDTO>> listInfo(String portraitId);

	ResponseBase<Boolean> jobFlag(String id,Integer jobFlag);

	ResponseBase<Boolean> tagRunStatus(UserTagRunStatusModel model);

	List<UserGroupPortrait> loadRpcJobAddData();

	List<UserGroupPortrait> loadRpcJobDeleteData();
}
