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

package com.zcunsoft.clklog.sysmgmt.domains;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * 用户项目角色表
 */
@Entity
@Schema(description = "用户项目角色表")
@Table(name = "sys_user_project_role")
@Data
public class UserProjectRole implements Serializable {

    /**
     * 记录ID.
     */
    @Id
    @Column(length = 36)
    @Schema(description = "主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String id;

    /**
     * 用户ID.
     */
    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String userId;

    /**
     * 项目编码.
     */
    @Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String projectName;

    /**
     * 角色ID.
     */
    @Schema(description = "角色ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String roleId;
}
