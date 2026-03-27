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

import com.zcunsoft.clklog.sysmgmt.domains.UserProjectRole;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户视图类
 */
@Schema(description = "用户视图类")
@Data
public class UserDTO {
    /**
     * 用户ID
     */
    @Schema(description = "用户ID", example = "72754fa3-040a-4177-8edb-2a2df81b7847")
    private String userId;

    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "clklog")
    private String userName;

    /**
     * 显示名称
     */
    @Schema(description = "显示名称", example = "clklog")
    private String displayName;

    /**
     * 创建用户
     */
    @Schema(description = "创建用户", example = "clklog")
    private String createuser;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Timestamp createtime;

    /**
     * 修改用户
     */
    @Schema(description = "修改用户", example = "clklog")
    private String modifyuser;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    private Timestamp modifytime;

    /**
     * 最后登录时间
     */
    @Schema(description = "最后登录时间")
    private Timestamp lastlogintime;

    /**
     * 用户项目角色
     */
    @Schema(description = "用户项目角色")
    private List<UserProjectRole> roles = new ArrayList<UserProjectRole>();

    public List<UserProjectRole> getRoles() {
        return roles;
    }
}
