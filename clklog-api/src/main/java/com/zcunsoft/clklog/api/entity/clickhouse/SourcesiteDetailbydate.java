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
 * 来源网站详情表.
 */
@Entity(name = "sourcesite_detail_bydate")
@Data
@EqualsAndHashCode(callSuper=true)
public class SourcesiteDetailbydate extends BaseDetailbydate {

    /**
     * 来源网站
     */
    @Column
    String sourcesite;

    /**
     * 最近一次站外前向地址.
     */
    @Column
    String latestReferrer;
}
