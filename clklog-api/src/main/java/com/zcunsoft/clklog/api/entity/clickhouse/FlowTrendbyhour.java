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
 * 趋势详情按小时统计表.
 */
@Entity(name = "flow_trend_byhour")
@Data
public class FlowTrendbyhour {

    /**
     * 统计日期.
     */
    @Id
    @Column
    Timestamp statDate;

    /**
     * The Stat hour.
     */
    @Id
    @Column
    String statHour;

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
     * 浏览量.
     */
    @Column
    Long pv;

    /**
     * 访问次数.
     */
    @Column
    Long visitCount;

    /**
     * 访客数.
     */
    @Column
    Long uv;

    /**
     * 新访客数.
     */
    @Column
    Long newUv;

    /**
     * Ip数.
     */
    @Column
    Long ipCount;

    /**
     * 访问时长
     */
    @Column
    Long visitTime;

    /**
     * 跳出次数.
     */
    @Column
    Long bounceCount;

    /**
     * 更新时间.
     */
    @Column
    Timestamp updateTime;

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
}
