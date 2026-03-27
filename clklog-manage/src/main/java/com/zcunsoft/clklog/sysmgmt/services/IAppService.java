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

package com.zcunsoft.clklog.sysmgmt.services;

import com.zcunsoft.clklog.sysmgmt.domains.Application;
import com.zcunsoft.clklog.sysmgmt.dto.AppDTO;
import com.zcunsoft.clklog.sysmgmt.dto.AppQueryDTO;
import com.zcunsoft.clklog.sysmgmt.dto.CommonIdDTO;
import com.zcunsoft.clklog.sysmgmt.dto.ListWithTotalCount;
import com.zcunsoft.clklog.sysmgmt.models.request.AppAddModel;
import com.zcunsoft.clklog.sysmgmt.models.request.AppEditModel;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;

/**
 * 应用管理服务接口.
 */
public interface IAppService {
	/**
	 * 获取应用.
	 *
	 * @param appId 应用ID
	 * @return 获取应用的响应
	 */
	ResponseBase<AppDTO> get(String appId);

	/**
	 * 添加应用.
	 *
	 * @param appAddModel 应用信息
	 * @return 添加应用的响应
	 */
	ResponseBase<CommonIdDTO> add(AppAddModel appAddModel);

	/**
	 * 编辑应用.
	 *
	 * @param appEditModel 应用信息
	 * @return 编辑应用的响应
	 */
	ResponseBase<Boolean> edit(AppEditModel appEditModel);

	/**
	 * 删除应用.
	 *
	 * @param appId 应用ID
	 * @return 删除应用的响应
	 */
	ResponseBase<Boolean> delete(String appId);

	/**
	 * 获取应用列表.
	 *
	 * @param queryReq 获取应用列表的请求
	 * @return 获取应用列表的响应
	 */
	ResponseBase<ListWithTotalCount<AppDTO>> getAppPageList(AppQueryDTO queryReq);

	/**
	 * 通过uri获取应用.
	 *
	 * @param uri uri地址
	 * @return 应用信息
	 */
	Application getByUri(String uri);

	/**
	 * 获取最近创建的应用
	 *
	 * @return 应用信息
	 */
	Application getLatestApp();
}
