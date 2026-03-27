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

package com.zcunsoft.clklog.sql.utils;

import org.springframework.util.StringUtils;

/**
 * 事件存储
 * 
 * @author cheng
 *
 */
public interface EventStorage {

	/**
	 * 事件表占位符
	 */
	String PLACEHOLDER_LOG_EVENT = "${log_event}";
	/**
	 * 用户表占位符
	 */
	String PLACEHOLDER_LOG_USER = "${log_user}";
	/**
	 * 安全的datetime类型占位符
	 */
	String SAFE_DATETIME = "_SAFE_DATETIME_";
	
	/**
	 * 获取事件属性占位符
	 * 
	 * @param propertyName 属性名称
	 * @return 占位符
	 */
	static String eventProperty(String properyName) {
		return eventProperty(properyName, null, null);
	}

	/**
	 * 获取事件属性占位符
	 * 
	 * @param propertyName 属性名称
	 * @param type         转为类型
	 * @return 占位符
	 */
	static String eventProperty(String properyName, String type) {
		return eventProperty(properyName, type, null);
	}

	/**
	 * 获取事件属性占位符
	 * 
	 * @param properyName     属性名称
	 * @param type            转为类型
	 * @param collectionAlias 集合别名
	 * @return 占位符
	 */
	static String eventProperty(String properyName, String type, String collectionAlias) {
		StringBuilder sb = new StringBuilder("${");
		if (StringUtils.hasText(collectionAlias)) {
			sb.append(collectionAlias);
			sb.append(".");
		}
		sb.append("ep_");
		sb.append(properyName);
		if (StringUtils.hasText(type)) {
			sb.append(":");
			sb.append(type);
		}
		sb.append("}");
		return sb.toString();
	}

	/**
	 * 获取用户属性占位符
	 * 
	 * @param propertyName 属性名称
	 * @return 占位符
	 */
	static String userProperty(String properyName) {
		return userProperty(properyName, null, null);
	}

	/**
	 * 获取用户属性占位符
	 * 
	 * @param propertyName 属性名称
	 * @param type         转为类型
	 * @return 占位符
	 */
	static String userProperty(String properyName, String type) {
		return userProperty(properyName, type, null);
	}

	/**
	 * 获取用户属性占位符
	 * 
	 * @param properyName     属性名称
	 * @param type            转为类型
	 * @param collectionAlias 集合别名
	 * @return 占位符
	 */
	static String userProperty(String properyName, String type, String collectionAlias) {
		StringBuilder sb = new StringBuilder("${");
		if (StringUtils.hasText(collectionAlias)) {
			sb.append(collectionAlias);
			sb.append(".");
		}
		sb.append("up_");
		sb.append(properyName);
		if (StringUtils.hasText(type)) {
			sb.append(":");
			sb.append(type);
		}
		sb.append("}");
		return sb.toString();
	}

	/**
	 * 绑定对象名称
	 * 
	 * @param sql         带占位符的sql
	 * @param projectName 项目名称
	 * @return 绑定后的sql
	 */
	String bind(String sql, String projectName);

	/**
	 * 存储类型
	 * 
	 * @return
	 */
	String type();

}
