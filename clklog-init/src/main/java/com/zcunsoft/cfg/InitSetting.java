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

package com.zcunsoft.cfg;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.sql.Timestamp;
import java.util.List;


/**
 * Init服务配置.
 */
@ConfigurationProperties("init")
@Data
public class InitSetting {

    /**
     * 数据库名
     */
    private String logDb = "clklog";

    /**
     * 资源目录
     */
    private String resourcePath = "";

    /**
     * 脚本目录
     */
    private String scriptPath = "scripts";

    /**
     * 是否启用quartz
     */
    private boolean quartzEnabled = true;

    /**
     * 统计脚本cron配置
     */
    private List<String> quartz;

    /**
     * 是否是clickhouse cluster
     */
    private boolean clusterClickhouse = false;

    /**
     * 历史计算时间范围
     */
    private List<String> calcDateScope;

    /**
     * 会话计算跨eventSessionAcrossDay天计算
     */
    private int eventSessionAcrossDay = 2;

    /**
     * 统计计算间隔
     */
    private int statInterval = 300000;

    /**
     * 脚本执行一个脚本后的sleep毫秒数
     */
    private int sleepMillisecAfterOneScript = 2000;

    /**
     * Mysql Host
     */
    private String mysqlHost="mysql";

    /**
     * Mysql DB
     */
    private String mysqlDb;

    /**
     * Mysql UserName
     */
    private String mysqlUserName = "root";

    /**
     * Mysql Password
     */
    private String mysqlPassword = "";

    /**
     * ClkLog自带统计脚本执行cron
     */
    private String quartzScriptsCron = "";

    /**
     * 初始化表类型
     */
    private List<String> scriptInitTableTypes;

    /**
     * 初始化表的脚本目录
     */
    private String scriptInitPath = "scripts_init";

    /**
     * 系统开始运行日期
     */
    private Timestamp systemStartDate = Timestamp.valueOf("2024-01-01 00:00:00");
}
