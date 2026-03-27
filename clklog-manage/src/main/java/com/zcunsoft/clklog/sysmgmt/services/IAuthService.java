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

import com.zcunsoft.clklog.sysmgmt.dto.*;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;

import java.util.HashMap;
import java.util.List;

/**
 * 认证服务接口.
 */
public interface IAuthService {
    /**
     * 检查用户是否有访问uri的接口的授权.
     *
     * @param token   用户token
     * @param uri     地址
     * @param apiName 接口名称
     * @return 是否授权
     */
    boolean check(String token, String uri, String apiName);

    /**
     * 登录响应.
     *
     * @param usrLogin 用户登录信息
     * @return 登录响应
     */
    ResponseBase<UserInfoDTO> login(UserLoginDTO usrLogin);

    /**
     * 获取用户.
     *
     * @return 用户表
     */
    ResponseBase<HashMap<String,Object>> getUser();

    /**
     * 获取用户的菜单列表.
     *
     * @param authMenuQueryDTO 用户和项目编码
     * @return 菜单列表
     */
    ResponseBase<List<MenuTree>> getMenuList(AuthMenuQueryDTO authMenuQueryDTO);

    /**
     * 获取应用的所有菜单.
     *
     * @param appId 应用ID
     * @return 菜单列表
     */
    ResponseBase<List<MenuTree>> getMenuAllList(String appId);
}
