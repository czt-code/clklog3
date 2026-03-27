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

package com.zcunsoft.clklog.sysmgmt.models.request;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 获取角色列表接口(不分页)请求类
 */
@Schema(description = "获取角色列表接口(不分页)请求类")
public class RoleGetListModel {
    /**
     * 是否包含sysadmin角色
     */
    @Schema(description = "是否包含sysadmin角色", required = true, example = "true")
    private boolean includeSysAdmin;

    public boolean isIncludeSysAdmin() {
        return includeSysAdmin;
    }

    public void setIncludeSysAdmin(boolean includeSysAdmin) {
        this.includeSysAdmin = includeSysAdmin;
    }
}
