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

package com.zcunsoft.clklog.manage.entity.mysql;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.sql.Timestamp;

/**
 * 全局项目配置
 */
@Entity(name = "tbl_global_setting")
@Data
public class TblGlobalSetting {
    /**
     * 项目ID.
     */
    @Id
    @Column(length = 36)
    private String id;

    /**
     * 排除的IP地址.
     */
    @Column(columnDefinition = "TEXT")
    private String excludedIp;

    /**
     * 排除的用户代理列表.
     */
    @Column(columnDefinition = "TEXT")
    private String excludedUa;

    /**
     * 排除的URL参数列表.
     */
    @Column(columnDefinition = "TEXT")
    private String excludedUrlParams;

    /**
     * 站内搜索关键词参数.
     */
    @Column(columnDefinition = "TEXT")
    private String searchwordKey;

    /**
     * 站内搜索关键词参数分类.
     */
    @Column(columnDefinition = "TEXT")
    private String searchwordCategoryKey;

    /**
     * 更新时间.
     */
    @Column
    Timestamp updateTime;

}
