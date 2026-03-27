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

package com.zcunsoft.clklog.ups.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.zcunsoft.clklog.ups.domains.UserGroupPortraitInfo;

@Transactional
public interface IUserGroupPortraitInfoRepository extends PagingAndSortingRepository<UserGroupPortraitInfo, String>,
		JpaSpecificationExecutor<UserGroupPortraitInfo> {

	@Query("SELECT gpi FROM user_group_portrait_info gpi LEFT JOIN FETCH gpi.groupPortrait where gpi.id = :id AND gpi.delFlag = 0")
	Optional<UserGroupPortraitInfo> findByIdFetchGroupPortrait(@Param("id") String id);

	List<UserGroupPortraitInfo> findByGroupPortrait_idAndDelFlagOrderByOrderNoAsc(String id, Integer delFlag);

}
