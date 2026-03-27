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

import java.sql.Timestamp;


/**
 * 用户菜单信息
 */
public interface UserMenuInterface {


    public String getId();

    public String getUserId();

    public String getProjectName();

    public String getMenuId();

    public String getParentMenuId();

    public String getName();

    public String getPath();

    public String getComponent();

    public String getComponentUri();

    public String getIcon();

    public int getOrderNumber();

    public boolean isHidden();

    public String getAppId();

    public String getMenuPath();

    public String getPerms();

    public Timestamp getCreatetime();

    public Timestamp getModifytime();
}
