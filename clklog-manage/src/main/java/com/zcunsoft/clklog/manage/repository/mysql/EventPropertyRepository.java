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

import com.zcunsoft.clklog.manage.entity.mysql.TblEventProperty;
import com.zcunsoft.clklog.manage.models.eventproperty.EventPropertyExtendInterface;
import com.zcunsoft.clklog.manage.models.eventproperty.EventPropertyExtendSlimInterface;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 事件属性的数据访问仓库
 */
@Repository
public interface EventPropertyRepository
		extends PagingAndSortingRepository<TblEventProperty, String>, JpaSpecificationExecutor<TblEventProperty> {

	@Query(value = "select t1.meta_event_id as metaEventId,t1.property_id as propertyId,t2.name as name,t2.display_name as displayName,"
			+ " t2.status as status,t2.type as type,t2.data_type as dataType,t2.precisions as precisions,"
			+ " t2.tag as tag,t2.remark as remark,t2.group_name as groupName,t1.order_num as propertyOrderNum, t2.display as display"
			+ " from tbl_event_property t1,tbl_normal_property t2 where t1.property_id=t2.normal_property_id and t1.meta_event_id=?1"
			+ " order by t1.order_num asc,t2.create_time asc ", nativeQuery = true)
	List<EventPropertyExtendInterface> findAllByMetaEventIdOrderByCrtTimeAsc(String metaEventId);

	List<TblEventProperty> findAllByMetaEventIdAndPropertyId(String metaEventId, String propertyId);

	List<TblEventProperty> findAllByMetaEventId(String metaEventId);

	@Query(value = "select t1.meta_event_id as metaEventId,t1.property_id as propertyId, t2.name as propertyName,t2.data_type as dataType,t2.display_name as propertyDisplayName,t3.name as eventName,"
			+ " coalesce(t3.group_name, '默认') as groupName, coalesce(t1.order_num,0) propertyOrderNum,"
			+ " t3.display_name displayName, t3.name name, coalesce(t3.order_num,0) orderNum"
			+ " from tbl_meta_event t3,tbl_event_property t1,tbl_normal_property t2"
			+ " where t1.property_id=t2.normal_property_id and t1.meta_event_id=t3.meta_event_id and t3.project_name=:projectName"
//			+ " order by t1.order_num asc,t3.create_time asc "
			+ " UNION"
			+ " select t3.meta_event_id as metaEventId, t2.normal_property_id  as propertyId, t2.name as propertyName, t2.data_type as dataType, t2.display_name as propertyDisplayName, t3.name as eventName,"
			+ " coalesce(t3.group_name, '默认') as groupName, coalesce(t2.order_num, 0) propertyOrderNum,"
			+ "	t3.display_name displayName, t3.name name, coalesce(t3.order_num, 0) orderNum"
			+ "	from tbl_normal_property t2"
			+ "	inner join tbl_meta_event t3 on 1=1 and t2.project_name =:projectName and t3.project_name =:projectName"
			+ "	where t2.is_common = true", nativeQuery = true)
	@Deprecated
	List<EventPropertyExtendInterface> findAllByProjectNameOrderByCrtTimeAsc(@Param("projectName") String projectName);

	@Query(value = "select t1.meta_event_id as metaEventId,t1.property_id as propertyId, t2.name as propertyName,t2.data_type as dataType,t2.display_name as propertyDisplayName,t3.name as eventName,"
			+ " coalesce(t3.group_name, '默认') as groupName, coalesce(t1.order_num,0) propertyOrderNum,"
			+ " t3.display_name displayName, t3.name name, coalesce(t3.order_num,0) orderNum"
			+ " from tbl_meta_event t3,tbl_event_property t1,tbl_normal_property t2"
			+ " where t1.property_id=t2.normal_property_id and t1.meta_event_id=t3.meta_event_id and t3.project_name=:projectName"
			+ " order by t3.order_num asc,t1.order_num asc ", nativeQuery = true)
	List<EventPropertyExtendInterface> findNonCommonByProjectNameOrderByCrtTimeAsc(
			@Param("projectName") String projectName);

	@Query(value = "select  t2.normal_property_id  as propertyId, t2.name as propertyName, t2.data_type as dataType, t2.display_name as propertyDisplayName,"
			+ " coalesce(t2.order_num, 0) propertyOrderNum"
			+ "	from tbl_normal_property t2"
			+ "	where t2.project_name =:projectName and t2.is_common = true"
			+ " order by t2.order_num asc,t2.create_time asc ", nativeQuery = true)
	List<EventPropertyExtendInterface> findCommonByProjectNameOrderByCrtTimeAsc(
			@Param("projectName") String projectName);

	void deleteByPropertyId(String propertyId);

	@Query(value = "select t1.meta_event_id as metaEventId,t1.property_id as propertyId, t2.name as propertyName,t2.data_type as dataType,t2.display_name as propertyDisplayName,t3.name as eventName,"
			+ " t1.order_num propertyOrderNum," + " t3.display_name displayName, t3.name name, t3.order_num orderNum"
			+ " from tbl_meta_event t3,tbl_event_property t1,tbl_normal_property t2"
			+ " where t1.property_id=t2.normal_property_id and t1.meta_event_id=t3.meta_event_id and t3.project_name=:projectName", nativeQuery = true)
	List<EventPropertyExtendInterface> findAllExtendPropertiesByProjectName(@Param("projectName") String projectName);

	@Query(value = "select t3.meta_event_id as metaEventId,t3.name as eventName from tbl_meta_event t3 where t3.project_name=:projectName", nativeQuery = true)
	List<EventPropertyExtendInterface> findAllEventByProjectName(@Param("projectName") String projectName);

	@Query(value = "select t3.meta_event_id as metaEventId,t3.name as eventName,t3.project_name as projectName from tbl_meta_event t3 where t3.status='启用'", nativeQuery = true)
	List<EventPropertyExtendSlimInterface> findAllEvent();

	@Query(value = "select t3.meta_event_id as metaEventId,t3.name as eventName,t3.project_name as projectName,t2.name as propertyName,t2.data_type as dataType"
			+ " from tbl_meta_event t3,tbl_event_property t1,tbl_normal_property t2"
			+ " where t1.property_id=t2.normal_property_id and t1.meta_event_id=t3.meta_event_id and t3.status='启用' and t2.status='启用'", nativeQuery = true)
	List<EventPropertyExtendSlimInterface> findAllExtendProperties();
}
