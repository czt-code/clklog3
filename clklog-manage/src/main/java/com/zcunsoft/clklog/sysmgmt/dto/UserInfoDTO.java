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

package com.zcunsoft.clklog.sysmgmt.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户信息
 */
@Schema(description = "用户信息")
@Data
public class UserInfoDTO {
    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "admin")
    private String userName;

    /**
     * 显示名称
     */
    @Schema(description = "显示名称", example = "管理员")
    private String displayName;

    /**
     * Token
     */
    @Schema(description = "Token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c")
    private String token;

    /**
     * 菜单列表
     */
    @Schema(description = "菜单列表")
    private List<MenuDTO> menu = new ArrayList<MenuDTO>();

    /**
     * 项目列表
     */
    @Schema(description = "项目列表")
    private List<String> projectNameList = new ArrayList<String>();
 }
