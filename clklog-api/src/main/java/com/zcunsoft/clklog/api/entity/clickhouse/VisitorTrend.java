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

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.sql.Timestamp;

/**
 * 用户维度趋势.
 */
@Entity(name = "visitor_trend")
@Data
public class VisitorTrend {
    /**
     * 时间维度类型
     */
    @Column
    private String timeType;

    /**
     * 维度类型(活跃、回流等)
     */
    @Column
    private String  type;


    /**
     * 项目编码.
     */
    @Column
    String projectName;

    /**
     * 时间范围
     */
    @Column
    private String  timeScope;

    /**
     * 渠道.
     */
    @Id
    @Column
    String lib;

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
     * type=active. count1为活跃用户数；type=revisit,count1为回流用户数
     */
    @Column
    Long count1;

    /**
     *  type=active. count2为活跃新用户数；type=revisit,count2为连续活跃用户数
     */
    @Column
    Long count2;

    /**
     * 更新时间.
     */
    @Column
    Timestamp updateTime;
}
