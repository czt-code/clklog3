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

import com.zcunsoft.clklog.manage.entity.mysql.TblNormalProperty;
import com.zcunsoft.clklog.manage.models.normalproperty.*;

import java.util.Collection;
import java.util.List;

/**
 * 基本属性管理服务接口
 */
public interface INormalPropertyService {

	/**
	 *
	 * 添加基本属性
	 *
	 * @param editor 操作者
	 * @param addNormalPropertyRequest 添加属性的请求
	 * @return 添加基本属性的响应
	 */
	AddNormalPropertyResponse addNormalProperty(String editor, AddNormalPropertyRequest addNormalPropertyRequest);

	/**
	 * 删除基本属性
	 *
	 * @param editor 操作者
	 * @param delNormalPropertyRequest 删除基本属性的请求
	 */
    DeleteNormalPropertyResponse deleteNormalProperty(String editor, DeleteNormalPropertyRequest delNormalPropertyRequest);

	/**
	 * 编辑基本属性
	 *
	 * @param editor 操作者
	 * @param editNormalPropertyRequest 编辑基本属性的请求
	 */
    EditNormalPropertyResponse editNormalProperty(String editor, EditNormalPropertyRequest editNormalPropertyRequest);

	/**
	 * 获取单个基本属性
	 *
	 * @param getNormalPropertyRequest 获取单个属性的请求
	 * @return 获取单个基本属性的响应
	 */
	GetNormalPropertyResponse getNormalProperty(GetNormalPropertyRequest getNormalPropertyRequest);

	/**
	 * 获取所有基本属性分组
	 *
	 * @param getNormalPropertyBaseRequest 获取所有属性分组的请求
	 * @return 获取所有基本属性分组的响应
	 */
	GetNormalPropertyGroupNameListResponse getNormalPropertyGroupNameList(
			GetNormalPropertyBaseRequest getNormalPropertyBaseRequest);

	/**
	 * 获取所有基本属性
	 *
	 * @param getNormalPropertyListRequest 获取所有基本属性的请求
	 * @return 基本属性列表
	 */
	List<NormalPropertyGroup> getNormalPropertyList(GetNormalPropertyListRequest getNormalPropertyListRequest);

	/**
	 * 获取基本属性列表(不分组)
	 *
	 * @param getNormalPropertyListRequest 获取基本属性的请求
	 * @return {@link GetNormalPropertyListNoGroupResponse }
	 */
	GetNormalPropertyListNoGroupResponse getNormalPropertyListNoGroup(
			GetNormalPropertyListRequest getNormalPropertyListRequest);

	/**
	 * 分页获取基本属性列表
	 *
	 * @param queryNormalPropertyRequest 获取基本属性列表的请求
	 * @return 获取基本属性列表的响应
	 */
	QueryNormalPropertyResponseData getNormalPropertyPageList(QueryNormalPropertyRequest queryNormalPropertyRequest);

	/**
	 * 获取所有基本属性标签
	 *
	 * @param getNormalPropertyBaseRequest 获取所有基本属性标签的请求
	 * @return 获取所有基本属性标签的响应
	 */
	GetNormalPropertyTagListResponse getNormalPropertyTagList(
			GetNormalPropertyBaseRequest getNormalPropertyBaseRequest);

	/**
	 * 获取基本属性列表
	 *
	 * @param queryNormalPropertyRequest 获取属性清单的请求
	 * @return 基本属性列表
	 */
	List<TblNormalProperty> getPropertyList(QueryNormalPropertyRequest queryNormalPropertyRequest);

	/**
	 * 保存通用属性
	 *
	 * @param editor 操作者
	 * @param projectName 项目编码
	 * @param properties 属性集合
	 * @return 属性数量
	 */
	int saveCommonProperties(String editor, String projectName, Collection<PropertyImportModel> properties);

	/**
	 * 保存用户属性
	 *
	 * @param editor 操作者
	 * @param projectName 项目编码
	 * @param properties 属性集合
	 * @return 属性数量
	 */
	int saveUserProperties(String editor, String projectName, Collection<PropertyImportModel> properties);
}
