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

package com.zcunsoft.clklog.common.model;


import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 用户信息.
 */
@Data
public class UserInfo implements Serializable {

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 用户名
     */
    private String userName;

    /**
     * 密码
     */
    private String password;

    /**
     * 显示名
     */
    private String displayName;

    /**
     * 创建时间
     */
    private Timestamp createtime;

    /**
     * 创建者
     */
    private String createuser;

    /**
     * 修改时间
     */
    private Timestamp modifytime;

    /**
     * 修改者
     */
    private String modifyuser;

}
