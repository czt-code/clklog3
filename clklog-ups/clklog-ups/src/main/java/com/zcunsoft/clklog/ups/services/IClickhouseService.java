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

import com.zcunsoft.clklog.ups.dto.*;
import com.zcunsoft.clklog.ups.models.request.UserTagAndValueQueryModel;
import com.zcunsoft.clklog.ups.models.request.UserTagHistoryQueryModel;
import com.zcunsoft.clklog.ups.models.request.UserTagHistoryQueryPageModel;
import com.zcunsoft.clklog.ups.models.request.UserInfoPageQueryModel;

import java.util.List;
import java.util.Map;

public interface IClickhouseService {

	ListWithTotalCount<UserInfoHistoryDTO> getHistoryDataPageList(String tableName,
			UserTagHistoryQueryPageModel queryReq);

	List<Map<String, Object>> getHistoryDataByDay(String tableName, UserTagHistoryQueryModel queryReq);

	List<UserDistributeStatsDTO> getUserDistributeStats(String tableName, String valueType);

	ListWithTotalCount<UserInfoHistoryDTO> getUserPageList(String tableName, String valueType,
			UserInfoPageQueryModel queryReq);

	List<UserPortraitTagAndValueDTO> getUserPortraitTagAndValue(UserTagAndValueQueryModel model);

	LongWrapper countUser(String projectName);

	/**
	 * 查询群画像人群占比
	 * 
	 * @param portraitName 群画像id
	 * @return
	 */
	List<EstimateResult> queryUserGroupPortraitComparison(String portraitName);

}
