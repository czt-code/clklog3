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

package com.zcunsoft.clklog.api.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.zcunsoft.clklog.api.entity.ck.LogUserProperty;

/**
 * 用户属性的数据访问仓库
 */
@Repository
public interface LogUserPropertyRepository extends BaseRepository<LogUserProperty, String> {

	/**
	 * 获取项目的用户属性清单.
	 *
	 * @param projectName 项目编码
	 * @return 用户属性列表
	 */
	List<LogUserProperty> findByProjectNameOrderByPropertyOrderNum(String projectName);

}
