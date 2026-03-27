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

package com.zcunsoft.clklog.sysmgmt.services;

import com.zcunsoft.clklog.sysmgmt.domains.UserProjectRole;

import java.util.List;

/**
 * 用户项目角色服务接口
 */
public interface IUserProjectRoleService {
    /**
     * 删除用户的项目角色
     *
     * @param userId 用户ID
     */
    public void deleteByUserId(String userId);

    /**
     * 获取用户的项目角色.
     *
     * @param userId 用户ID
     * @return 项目角色列表
     */
    public List<UserProjectRole> selectListByUserId(String userId);

    /**
     * 获取用户指定项目的项目角色.
     *
     * @param userId      用户ID
     * @param projectName 项目编码
     * @return 项目角色列表
     */
    public List<UserProjectRole> selectListByUserIdAndProjectName(String userId, String projectName);

    /**
     * 获取用户的项目列表
     *
     * @param userId 用户ID
     * @return 项目列表
     */
    public List<String> selectProjectNameListByUserId(String userId);
}
