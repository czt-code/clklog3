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

/**
 * 用户访问页统计分布表.
 */
@Entity(name = "user_visituri_stat_bydate")
@Data
public class UserVisituriStatbydate {

    /**
     * 统计日期.
     */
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

    /**
     * 访问页数为1个的访客数.
     */
    @Column
    private Long pv1Uv = 0L;

    /**
     * 访问页数为2到5个的访客数.
     */
    @Column
    private Long pv2_5Uv = 0L;

    /**
     * 访问页数为6到10个的访客数.
     */
    @Column
    private Long pv6_10Uv = 0L;

    /**
     * 访问页数为11到20个的访客数.
     */
    @Column
    private Long pv11_20Uv = 0L;

    /**
     * 访问页数为21到30个的访客数.
     */
    @Column
    private Long pv21_30Uv = 0L;

    /**
     * 访问页数为31到40个的访客数.
     */
    @Column
    private Long pv31_40Uv = 0L;

    /**
     * 访问页数为41到50个的访客数.
     */
    @Column
    private Long pv41_50Uv = 0L;

    /**
     * 访问页数为51到100个的访客数.
     */
    @Column
    private Long pv51_100Uv = 0L;

    /**
     * 访问页数为101个以上的访客数.
     */
    @Column
    private Long pv101Uv = 0L;


    @Column
    private Long v1Uri = 0L;

    @Column
    private Long v2_5Uri = 0L;

    @Column
    private Long v6_10Uri = 0L;

    @Column
    private Long v11_20Uri = 0L;

    @Column
    private Long v21_30Uri = 0L;

    @Column
    private Long v31_40Uri = 0L;

    @Column
    private Long v41_50Uri = 0L;

    @Column
    private Long v51_100Uri = 0L;

    @Column
    private Long v100Uri = 0L;
}
