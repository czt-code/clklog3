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


import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.sql.Timestamp;

@Entity(name = "user_visit_stat_bydate")
@Data
public class UserVisitStatbydate {

	@Id
    @Column
    Timestamp statDate;

    /**
     * 渠道.
     */
    @Id
    @Column
    String lib;

    /**
     * 项目编码.
     */
    @Id
    @Column
    String projectName;

    /**
     * 国家
     */
    @Column
    String country;

    /**
     * 省份
     */
    @Column
    String province;

    /**
     * 是否首日访问.
     */
    @Column
    String isFirstDay;

    /**
     * 更新时间.
     */
    @Column
    Timestamp updateTime;

    @Column
    private Long v1Uv = 0L;

    @Column
    private Long v2Uv = 0L;

    @Column
    private Long v3Uv = 0L;

    @Column
    private Long v4Uv = 0L;

    @Column
    private Long v5Uv = 0L;

    @Column
    private Long v6Uv = 0L;

    @Column
    private Long v7Uv = 0L;

    @Column
    private Long v8Uv = 0L;

    @Column
    private Long v9Uv = 0L;

    @Column
    private Long v10Uv = 0L;

    @Column
    private Long v11_15Uv = 0L;

    @Column
    private Long v16_50Uv = 0L;

    @Column
    private Long v51_100Uv = 0L;

    @Column
    private Long v101_200Uv = 0L;

    @Column
    private Long v201_300Uv = 0L;

    @Column
    private Long v300Uv = 0L;

    @Column
    private Long vt0_10Uv = 0L;

    @Column
    private Long vt10_30Uv = 0L;

    @Column
    private Long vt30_60Uv = 0L;

    @Column
    private Long vt60_120Uv = 0L;

    @Column
    private Long vt120_180Uv = 0L;

    @Column
    private Long vt180_240Uv = 0L;

    @Column
    private Long vt240_300Uv = 0L;

    @Column
    private Long vt300_600Uv = 0L;

    @Column
    private Long vt600_1800Uv = 0L;

    @Column
    private Long vt1800_3600Uv = 0L;

    @Column
    private Long vt3600Uv = 0L;

}
