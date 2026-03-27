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

import java.sql.Timestamp;

/**
 * 角色视图类
 */
@Schema(description = "角色视图类")
@Data
public class RoleDTO {
    /**
     * 角色ID
     */
    @Schema(description = "角色ID", example = "72754fa3-040a-4177-8edb-2a2df81b7847")
    private String roleId;

    /**
     * 角色名称
     */
    @Schema(description = "角色名称", example = "admin")
    private String roleName;

    /**
     * 角色显示名称
     */
    @Schema(description = "角色显示名称", example = "超级管理员")
    private String displayName;

    /**
     * 排序号
     */
    @Schema(description = "排序号", example = "1")
    private int orderNumber;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private Timestamp createtime;

    /**
     * 修改时间
     */
    @Schema(description = "修改时间")
    private Timestamp modifytime;
}
