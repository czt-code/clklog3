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

import com.zcunsoft.clklog.sysmgmt.domains.UserMenuInterface;
import com.zcunsoft.clklog.sysmgmt.domains.UserProjectRole;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 用户项目角色仓库
 */
public interface IUserProjectRoleRepository extends
        PagingAndSortingRepository<UserProjectRole, String>, JpaSpecificationExecutor<UserProjectRole> {

    @Query("SELECT DISTINCT upr.projectName FROM UserProjectRole upr WHERE upr.userId = ?1")
    List<String> findProjectNamesByUserId(String userId);


    @Query(value = "SELECT DISTINCT concat(`ur`.`user_id`, `ur`.`project_name`, `m`.`menu_id`) AS `id`, `ur`.`user_id` AS `userId` , `ur`.`project_name` AS `projectName`, `m`.`menu_id` AS `menuId`, `m`.`parent_menu_id` AS `parentMenuId`, `m`.`app_id` AS `appId`, `m`.`name` AS `name` , `m`.`path` AS `path`, `m`.`component` AS `component`, `m`.`component_uri` AS `componentUri`, `m`.`icon` AS `icon`, `m`.`hidden` AS `hidden` , `m`.`menu_path` AS `menuPath`, `m`.`uri_path` AS `uriPath`, `m`.`order_number` AS `orderNumber`, `m`.`perms` AS `perms`, `m`.`createtime` AS `createtime` , `m`.`modifytime` AS `modifytime` FROM `sys_user_project_role` `ur` JOIN `sys_relation` `r` JOIN `sys_menu` `m` WHERE `ur`.`role_id` = `r`.`relation_id` AND `r`.`master_id` = `m`.`menu_id` and ur.user_id=:user_id", nativeQuery = true)
    List<UserMenuInterface> findPermsByUserId(@Param("user_id") String userId);

}
