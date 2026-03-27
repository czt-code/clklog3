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

package com.zcunsoft.clklog.sysmgmt.controllers;

import com.zcunsoft.clklog.common.utils.SecurityUtils;
import com.zcunsoft.clklog.sysmgmt.dto.*;
import com.zcunsoft.clklog.sysmgmt.models.response.ResponseBase;
import com.zcunsoft.clklog.sysmgmt.services.IAppService;
import com.zcunsoft.clklog.sysmgmt.services.IAuthService;
import com.zcunsoft.clklog.sysmgmt.services.IUserService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;

/**
 * 权限管理.
 */
@RestController
@RequestMapping(path = "/auth")
@Tag(name = "权限管理", description = "权限管理")
public class AuthController {
    @Resource
    IAuthService authService;

    @Resource
    IAppService appService;

    @Resource
    IUserService userService;

    @Hidden
    @Operation(summary = "检查权限")
    @ResponseBody
    @RequestMapping(path = "/check", method = RequestMethod.GET)
    public boolean check(String token, String uri, String apiName) {
        return authService.check(token, uri, apiName);
    }


    @Operation(summary = "用户登录")
    @RequestMapping(path = "/login", method = RequestMethod.POST)
    public ResponseBase<UserInfoDTO> login(@RequestBody UserLoginDTO usrLogin) {
        return authService.login(usrLogin);
    }

    @Hidden
    @Operation(summary = "获取用户信息")
    @RequestMapping(path = "/getUser", method = RequestMethod.POST)
    public ResponseBase<HashMap<String, Object>> getUser() {
        return authService.getUser();
    }

    @Operation(summary = "修改密码（登录用户）")
    @RequestMapping(path = "/modifyPassword", method = RequestMethod.POST)
    public ResponseBase<String> modifyPassword(@RequestBody AuthModifyPasswordDTO authModifyPasswordDTO) {
        return userService.modifyAuthPassword(SecurityUtils.getUserId(),authModifyPasswordDTO);
    }

    @Operation(summary = "获取菜单列表")
    @RequestMapping(path = "/getMenuList", method = RequestMethod.POST)
    public ResponseBase<List<MenuTree>> getMenuList(@RequestBody AuthMenuQueryDTO authMenuQueryDTO) {
        String userId = SecurityUtils.getUserId();
        String userName = SecurityUtils.getUsername();
        authMenuQueryDTO.setUserId(userId);
        if("clklog".equals(userName)){
            String appId = appService.getLatestApp().getAppId();
            return authService.getMenuAllList(appId);
        }
        return authService.getMenuList(authMenuQueryDTO);
    }

    @Hidden
    @Operation(summary = "测试接口")
    @ResponseBody
    @RequestMapping(path = "/test", method = RequestMethod.GET)
    public String test() {
        String userId = SecurityUtils.getUserId();
        String userName = SecurityUtils.getUsername();
        return userName + "：" + userId;
    }
}
