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

import com.zcunsoft.clklog.manage.entity.mysql.TblBookmark;

/**
 * 书签的数据访问仓库
 */
@Repository
public interface BookmarkRepository
		extends PagingAndSortingRepository<TblBookmark, String>, JpaSpecificationExecutor<TblBookmark> {

	/**
	 * 通过书签ID和操作者获取书签信息
	 *
	 * @param bookmarkId 书签ID
	 * @param creator 操作者
	 * @return 书签信息
	 */
	Optional<TblBookmark> findByBookmarkIdAndCreator(String bookmarkId, String creator);

	/**
	 * 通过书签ID和操作者删除书签信息
	 *
	 * @param creator  操作者
	 * @param ids 书签ID
	 */
	@Modifying
	@Query("DELETE FROM tbl_bookmark b WHERE b.creator = :creator AND b.bookmarkId in :ids")
	void deleteInBulkByCreatorAndIdIn(@Param("creator") String creator, @Param("ids") Collection<String> ids);

}
