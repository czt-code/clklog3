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

package com.zcunsoft.services;


import com.zcunsoft.cfg.InitSetting;
import com.zcunsoft.util.IOUtil;
import com.zcunsoft.util.TimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;


/**
 * 计算一般脚本的服务.
 */
@Service
public class NormalScriptServiceImpl implements INormalScriptService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final JdbcTemplate clickHouseJdbcTemplate;

    private final InitSetting setting;

    private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));
    private final ICommonService commonService;

    /**
     * Instantiates a new user trend service.
     *
     * @param clickHouseJdbcTemplate the click house jdbc template
     * @param setting                the setting
     */
    public NormalScriptServiceImpl(JdbcTemplate clickHouseJdbcTemplate, InitSetting setting, ICommonService commonService) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.setting = setting;
        this.commonService = commonService;
    }

    @Override
    public void calNormalScript(String script_name) {
        String tableName = script_name.replaceAll("-", "_");
        String sql = IOUtil.readFile(commonService.getScriptsPath() + tableName + ".sql");
        sql = sql.replace("${CLKLOG_LOG_DB}", setting.getLogDb());
        if (!sql.isEmpty()) {
            long now = TimeUtils.getEndTimeTs(setting.getStatInterval(), setting.getCalcDateScope());
            String statDate = yMdFORMAT.get().format(new Timestamp(now));
            sql = sql.replaceAll(":cal_date", statDate);
            sql = sql.replaceAll(":previous_date", yMdFORMAT.get().format(new Timestamp(now - 86400000L * (setting.getEventSessionAcrossDay() - 1))));
            if (script_name.equalsIgnoreCase("visitor_life_bydate") || script_name.equalsIgnoreCase("user_life_bydate")) {
                sql = sql.replaceAll(":before_date_1", yMdFORMAT.get().format(new Timestamp(now - 86400000)));
                sql = sql.replaceAll(":before_date_2", yMdFORMAT.get().format(new Timestamp(now - 86400000 * 2)));
                sql = sql.replaceAll(":before_date_3", yMdFORMAT.get().format(new Timestamp(now - 86400000 * 3)));
            }
            if (logger.isDebugEnabled()) {
                logger.debug(sql);
            }
            long l = System.currentTimeMillis();
            clickHouseJdbcTemplate.execute(sql);

            logger.info(" calc {} {} insert token {}", script_name, statDate, System.currentTimeMillis() - l);

            l = System.currentTimeMillis();
            if (setting.isClusterClickhouse()) {
                clickHouseJdbcTemplate.execute("optimize table " + setting.getLogDb() + "." + tableName + "_local on cluster bigdata  FINAL SETTINGS optimize_skip_merged_partitions=1");
            } else {
                clickHouseJdbcTemplate.execute("optimize table " + setting.getLogDb() + "." + tableName + " FINAL SETTINGS optimize_skip_merged_partitions=1");
            }

            logger.info(" calc {} {} optimize token {}", script_name, statDate, (System.currentTimeMillis() - l));
        }
    }
}
