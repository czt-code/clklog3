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

import com.zcunsoft.clklog.manage.entity.mysql.TblProjectStat;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

/**
 * 项目统计的数据访问仓库
 */
@Repository
public interface ProjectStatRepository extends PagingAndSortingRepository<TblProjectStat, String>, JpaSpecificationExecutor<TblProjectStat> {

    /**
     * 获取统计的项目数
     *
     * @return {@link Integer }
     */
    @Query(value = "select count(distinct(project_name)) as projectCount from tbl_project_stat", nativeQuery = true)
    Integer getStatProjectCount();
}
