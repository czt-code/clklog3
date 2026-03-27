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

import com.zcunsoft.clklog.manage.entity.mysql.TblNormalProperty;
import com.zcunsoft.clklog.manage.models.normalproperty.NormalPropertySimInterface;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 基本属性的数据访问仓库
 */
@Repository
public interface NormalPropertyRepository
		extends PagingAndSortingRepository<TblNormalProperty, String>, JpaSpecificationExecutor<TblNormalProperty> {

	/**
	 * 获取项目属性
	 *
	 * @return 基本属性列表
	 */
	List<TblNormalProperty> findAllByOrderByOrderNumAsc();

	List<TblNormalProperty> findAllByProjectName(String projectName, Sort sort);

	List<TblNormalProperty> findAllByProjectNameAndType(String projectName, String type, Sort sort);

	List<TblNormalProperty> findAllByProjectNameAndTypeAndIsCommon(String projectName, String type, Boolean isCommon,
			Sort sort);

    @Query(value = "select * from tbl_normal_property t where t.project_name=:project_name and t.name=:name", nativeQuery = true)
	List<TblNormalProperty> findAllByProjectNameAndName(@Param("project_name") String projectName, @Param("name") String name);

    @Query(value = "select * from tbl_normal_property t where t.project_name=:project_name and t.name=:name and t.type=:type", nativeQuery = true)
	Optional<TblNormalProperty> findTopByProjectNameAndNameAndType(@Param("project_name") String projectName, @Param("name") String name, @Param("type") String type);

	@Query(value = "SELECT MAX(t.order_num) FROM tbl_normal_property t WHERE t.project_name = :projectName"
			+ " AND t.type = :type AND (:isCommon is null or :isCommon = t.is_common)", nativeQuery = true)
	Optional<Integer> selectMaxOrder(@Param("projectName") String projectName, @Param("type") String type,
			@Param("isCommon") Boolean isCommon);

	/**
	 * 获取所有属性标签
	 *
	 * @return 属性标签列表
	 */
	@Query(value = "select t.tag as tag from tbl_normal_property t group by t.tag ", nativeQuery = true)
	List<String> findAllNormalPropertyTagGroupbyTag();

	/**
	 * 获取项目的基本属性的标签
	 *
	 * @param projectName 项目编码
	 * @return 标签列表
	 */
	@Query(value = "select t.tag as tag from tbl_normal_property t where t.project_name=?1 group by t.tag ", nativeQuery = true)
	List<String> findAllNormalPropertyTagGroupbyTag(String projectName);

	/**
	 * 获取所有属性分组
	 *
	 * @return 属性分组列表
	 */
	@Query(value = "select t.group_name as group_name from tbl_normal_property t group by t.group_name ", nativeQuery = true)
	List<String> findAllNormalPropertyGroupNameGroupbyGroupName();

	/**
	 * 获取项目属性
	 *
	 * @param projectName 项目编码
	 * @return 属性列表
	 */
	@Query(value = "select coalesce(t.group_name, '默认') as group_name from tbl_normal_property t where t.project_name=?1 group by coalesce(t.group_name, '默认')", nativeQuery = true)
	List<String> findAllNormalPropertyGroupNameGroupbyGroupName(String projectName);


	@Query(value = "select normal_property_id as propertyId,display_name as displayName,name,data_type as dataType,project_name as projectName from tbl_normal_property where type=:type and status=:status", nativeQuery = true)
	List<NormalPropertySimInterface> findAllByType(@Param("type") String type, @Param("status") String status);

	@Query(value = "select normal_property_id as propertyId,display_name as displayName,name,data_type as dataType,project_name as projectName from tbl_normal_property where type=:type and status=:status and is_common=:is_common", nativeQuery = true)
	List<NormalPropertySimInterface> findAllByTypeAndIsCommon(@Param("type") String type, @Param("status") String status, @Param("is_common") Boolean isCommon);
}
