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

package com.zcunsoft.clklog.processing.cfg;

import com.clickhouse.client.config.ClickHouseDefaults;
import com.clickhouse.jdbc.ClickHouseDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Properties;

/**
 * ClickHouse配置.
 */
@Configuration
@EnableTransactionManagement
public class ClickhouseConfig {

    /**
     * 注入 Clickhouse 配置项
     *
     * @return Clickhouse 配置项
     */
    @Bean(name = "clickhouseDataSource")
    @Primary
    public DataSource clickhouseDataSourceProperties(@Qualifier("clickhouseDbProperties") Properties clickhouseDbProperties) throws SQLException {
        clickhouseDbProperties.setProperty(ClickHouseDefaults.USER.getKey(), clickhouseDbProperties.getProperty("username"));
        return new ClickHouseDataSource(clickhouseDbProperties.getProperty("jdbc-url"), clickhouseDbProperties);
    }

    /**
     * 读取clickhouse配置项
     *
     * @return {@link Properties }
     */
    @Bean
    @ConfigurationProperties("spring.datasource.clickhouse")
    public Properties clickhouseDbProperties() {
        return new Properties();
    }

    /**
     * 获取clickhouse的JdbcTemplate
     *
     * @param dataSource clickhouse数据源
     * @return clickhouse的JdbcTemplate
     */
    @Bean(name = "clickHouseJdbcTemplate")
    public JdbcTemplate clickHouseJdbcTemplate(
            @Qualifier("clickhouseDataSource") DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }
}
