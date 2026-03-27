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

package com.zcunsoft.clklog.manage.repository.mysql;

import com.zcunsoft.clklog.manage.entity.mysql.TblMetaEvent;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 元事件的数据访问仓库
 */
@Repository
public interface MetaEventRepository
		extends PagingAndSortingRepository<TblMetaEvent, String>, JpaSpecificationExecutor<TblMetaEvent> {

	List<TblMetaEvent> findAllByProjectNameAndName(String projectName, String name);

	Optional<TblMetaEvent> findTopByProjectNameAndNameIgnoreCase(String projectName, String name);

	/**
	 * 获取所有事件标签
	 *
	 * @return 标签列表
	 */
	@Query(value = "select t.tag as tag from tbl_meta_event t group by t.tag ", nativeQuery = true)
	List<String> findAllMetaEventTagGroupbyTag();

	/**
	 * 获取项目事件标签
	 *
	 * @param projectName 项目编码
	 * @return 标签列表
	 */
	@Query(value = "select t.tag as tag from tbl_meta_event t where t.project_name=?1 group by t.tag ", nativeQuery = true)
	List<String> findAllMetaEventTagGroupbyTag(String projectName);

	/**
	 * 获取所有事件分组
	 *
	 * @return 事件分组列表
	 */
	@Query(value = "select t.group_name as group_name from tbl_meta_event t group by t.group_name ", nativeQuery = true)
	List<String> findAllMetaEventGroupNameGroupbyGroupName();

	/**
	 * 获取项目事件分组
	 *
	 * @param projectName 项目编码
	 * @return 事件分组列表
	 */
	@Query(value = "select t.group_name as group_name from tbl_meta_event t where t.project_name=?1 group by t.group_name ", nativeQuery = true)
	List<String> findAllMetaEventGroupNameGroupbyGroupName(String projectName);
}
