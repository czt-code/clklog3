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

import java.util.List;

import com.zcunsoft.clklog.manage.models.eventproperty.DeleteEventPropertyRequest;
import com.zcunsoft.clklog.manage.models.eventproperty.GroupedEvent;
import com.zcunsoft.clklog.manage.models.eventproperty.GroupedEvents;
import com.zcunsoft.clklog.manage.models.metaevent.AddMetaEventRequest;
import com.zcunsoft.clklog.manage.models.metaevent.EditMetaEventRequest;
import com.zcunsoft.clklog.manage.models.metaevent.GetMetaEventBaseRequest;
import com.zcunsoft.clklog.manage.models.metaevent.GetMetaEventTagListResponse;
import com.zcunsoft.clklog.manage.models.metaevent.ImportMetaEvent;
import com.zcunsoft.clklog.manage.models.metaevent.MetaEventDetail;
import com.zcunsoft.clklog.manage.models.metaevent.MetaEventSim;
import com.zcunsoft.clklog.manage.models.metaevent.QueryMetaEventRequest;
import com.zcunsoft.clklog.manage.models.metaevent.QueryMetaEventResponseData;

/**
 * 元事件管理服务接口
 */
public interface IMetaEventService {

	/**
	 * 获取单个事件
	 *
	 * @param eventId 事件ID
	 * @return 事件信息
	 */
	MetaEventDetail getMetaEvent(String eventId);

	/**
	 *
	 * 添加事件
	 *
	 * @param editor 操作者
	 * @param addMetaEventRequest 事情信息
	 * @return 事件ID
	 */
	String addMetaEvent(String editor, AddMetaEventRequest addMetaEventRequest);

	/**
	 * 编辑事件 <br>
	 * 当propertyIds列表不为空时，清空关联后添加
	 * @param editor 操作者
	 * @param editMetaEventRequest 事件信息
	 */
	void editMetaEvent(String editor, EditMetaEventRequest editMetaEventRequest);

	/**
	 * 删除事件
	 *
	 * @param editor 操作者
	 * @param ids 事件ID
	 * @return 删除事件的数量
	 */
	int deleteMetaEvent(String editor, String... ids);

	/**
	 * 获取事件列表
	 *
	 * @param queryMetaEventRequest 获取事件列表的请求
	 * @return 获取事件列表的响应
	 */
	QueryMetaEventResponseData getMetaEventPageList(QueryMetaEventRequest queryMetaEventRequest);

	/**
	 * 获取所有事件标签
	 *
	 * @param getMetaEventBaseRequest 获取所有事件标签的请求
	 * @return 获取所有事件标签的响应
	 */
	GetMetaEventTagListResponse getMetaEventTagList(GetMetaEventBaseRequest getMetaEventBaseRequest);

	/**
	 * 获取所有事件分组
	 *
	 * @param projectName 项目编码
	 * @return 事件分组列表
	 */
	List<String> getMetaEventGroupNameList(String projectName);

	/**
	 * 查找所有事件
	 *
	 * @param projectName 项目编码
	 * @return 事件分组信息
	 */
	GroupedEvents getGroupedProperties(String projectName);

	/**
	 * 删除事件属性
	 *
	 * @param deleteEventPropertyRequest 删除事件属性的请求
	 */
	@Deprecated
	void deleteEventProperty(DeleteEventPropertyRequest deleteEventPropertyRequest);

	/**
	 * 获取所有事件列表
	 *
	 * @param projectName 项目编码
	 * @return 事件列表
	 */
	List<MetaEventSim> getMetaEventList(String projectName);

	/**
	 * 导入事件 <br>
	 * 导入仅增加属性管理，不删除现有关联
	 *
	 * @param editor 操作者
	 * @param eventList 事件列表
	 * @param projectName 项目编码
	 * @return 事件数量
	 */
	int importMetaEvent(String editor, List<ImportMetaEvent> eventList, String projectName);
}
