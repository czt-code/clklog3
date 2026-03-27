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

package com.zcunsoft.clklog.api.entity.clickhouse;

import javax.persistence.Column;
import javax.persistence.Entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 受访页面详情表.
 */
@Entity(name = "visituri_detail_bydate")
@Data
@EqualsAndHashCode(callSuper=true)
public class VisituriDetailbydate extends BaseDetailbydate {

    /**
     * 受访页面.
     */
    @Column
    String uri;


    /**
     * 退出页次数.
     */
    @Column
    Long exitCount;

    /**
     * 入口页次数.
     */
    @Column
    Long entryCount;

    /**
     * 贡献下游浏览量的次数.
     */
    @Column
    Long downPvCount;

    /**
     * 页面标题.
     */
    @Column
    String title;

    /**
     * 受访页面路径.
     */
    @Column
    String uriPath;

    /**
     * 页面域名.
     */
    @Column
    String host;
}
