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

package com.zcunsoft.clklog.sysmgmt.repository;

import java.util.List;

import com.zcunsoft.clklog.sysmgmt.domains.MenuRoleInterface;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import com.zcunsoft.clklog.sysmgmt.domains.Menu;

/**
 * 菜单的数据访问仓库
 */
public interface IMenuRepository extends PagingAndSortingRepository<Menu, String>, JpaSpecificationExecutor<Menu> {

    @Query(value = "SELECT distinct a.* FROM sys_menu a, sys_relation b, sys_role c "
            + "WHERE a.menu_id = b.master_id AND b.relation_id = c.role_id"
            + " and c.role_id in (:roleIds) order by a.order_number", nativeQuery = true)
    List<Menu> findByRoleIds(@Param("roleIds") List<String> roleIds);


    @Query(value = "SELECT a.menu_id as menuId, a.app_id as appId, a.name, a.menu_path as menuPath, a.uri_path as uriPath , a.path, a.component, a.component_uri as componentUri, a.icon, a.parent_menu_id as parentMenuId, a.hidden, a.order_number as orderNumber, c.role_id as roleId, c.role_name as roleName, c.display_name as displayName , b.relation_id as relationId, b.master_id as masterId FROM sys_menu a, sys_relation b, sys_role c WHERE a.menu_id = b.master_id AND b.relation_id = c.role_id and a.app_id=:app_id and c.role_id in (:role_id) order by a.order_number", nativeQuery = true)
    List<MenuRoleInterface> findMenusByAppIdAndRoleId(@Param("app_id") String appId, @Param("role_id") List<String> roleId);

}
