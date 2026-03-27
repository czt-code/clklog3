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

package com.zcunsoft.clklog.manage.services;

import com.zcunsoft.clklog.manage.models.global.*;
import com.zcunsoft.clklog.manage.models.project.*;

/**
 * 管理服务接口.
 */
public interface IManageService {

	/**
	 * 保存全局项目配置.
	 *
	 * @param saveGlobalSettingRequest 全局项目配置
	 * @return 是否成功保存
	 */
	SaveSettingResponse saveSetting(SaveGlobalSettingRequest saveGlobalSettingRequest);

	/**
	 * 获取全局项目配置.
	 *
	 * @return 全局项目配置
	 */
	GetSettingResponse getSetting();

	/**
	 * 获取项目配置.
	 *
	 * @param getProjectRequest 获取项目配置的请求
	 * @return 项目配置
	 */
	GetProjectResponse getProject(GetProjectRequest getProjectRequest);

	/**
	 * 添加项目.
	 *
	 * @param addProjectRequest 项目信息
	 * @return 添加项目的响应结果
	 */
	AddProjectResponse addProject(AddProjectRequest addProjectRequest);

	/**
	 * 编辑项目.
	 *
	 * @param editProjectRequest 项目信息
	 */
    EditProjectResponse editProject(EditProjectRequest editProjectRequest);

	/**
	 * 删除项目.
	 *
	 * @param delProjectRequest 删除项目的请求
	 */
    DeleteProjectResponse deleteProject(DeleteProjectRequest delProjectRequest);

	/**
	 * 分页获取项目列表.
	 *
	 * @param queryProjectRequest 分页获取项目列表的请求
	 * @return 项目分页信息
	 */
	QueryProjectResponse getProjectPageList(QueryProjectRequest queryProjectRequest);

	/**
	 * 获取所有项目
	 *
	 * @return 项目列表
	 */
	GetProjectListResponse getProjectList();

	/**
	 * 获取项目统计信息.
	 *
	 * @param statGlobalRequest 获取项目统计信息的请求
	 * @return 统计信息
	 */
	GetStatResponse getStat(StatGlobalRequest statGlobalRequest);

	/**
	 * 统计项目.
	 */
	void statByProjectName();

	/**
	 * 缓存项目配置.
	 */
	void reloadProjectSetting();

	/**
	 * 缓存城市中英文对照表.
	 */
	void cacheCityEngChsMap();

	/**
	 * 缓存国家中英文对照表.
	 */
	void cacheCountryEngChsMap();

	/**
	 * 缓存手机型号品牌对照表.
	 */
	void cachePhoneModelBrandMap();

	/**
	 * 缓存事件、用户属性配置.
	 */
	void cacheEventAndUserPropConf();
}
