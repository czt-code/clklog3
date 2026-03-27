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

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.zcunsoft.clklog.manage.entity.mysql.TblFunnel;

/**
 * 漏斗的数据访问仓库
 */
@Repository
public interface FunnelRepository
		extends PagingAndSortingRepository<TblFunnel, String>, JpaSpecificationExecutor<TblFunnel> {

	Optional<TblFunnel> findByFunnelIdAndCreator(String funnelId, String creator);

	@Modifying
	@Query("DELETE FROM tbl_funnel f WHERE f.creator = :creator AND f.funnelId in :ids")
	void deleteInBulkByCreatorAndIdIn(@Param("creator") String creator, @Param("ids") Collection<String> ids);

}
