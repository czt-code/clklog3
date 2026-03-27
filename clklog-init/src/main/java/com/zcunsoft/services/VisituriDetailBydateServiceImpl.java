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
import java.util.ArrayList;
import java.util.List;


/**
 * 计算访问页面服务.
 */
@Service
public class VisituriDetailBydateServiceImpl implements IVisituriDetailBydateService {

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
    public VisituriDetailBydateServiceImpl(JdbcTemplate clickHouseJdbcTemplate, InitSetting setting, ICommonService commonService) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.setting = setting;
        this.commonService = commonService;
    }

    @Override
    public void calVisituriDetailBydateScript() {
        try {
            String script_name = "visituri_detail_bydate";
            String tableName = script_name.replaceAll("-", "_");
            String sql = IOUtil.readFile(commonService.getScriptsPath() + tableName + ".sql");
            sql = sql.replace("${CLKLOG_LOG_DB}", setting.getLogDb());
            if (!sql.isEmpty()) {
                long now = TimeUtils.getEndTimeTs(setting.getStatInterval(), setting.getCalcDateScope());
                String statDate = yMdFORMAT.get().format(new Timestamp(now));
                sql = sql.replaceAll(":cal_date", statDate);
                sql = sql.replaceAll(":previous_date", yMdFORMAT.get().format(new Timestamp(now - 86400000L * (setting.getEventSessionAcrossDay() - 1))));

                List<String> vdArrayGroup = new ArrayList<>();
                vdArrayGroup.add("lib,project_name,is_first_day,country,province,urlAndPathAndTitle");
                vdArrayGroup.add("project_name,urlAndPathAndTitle");
                vdArrayGroup.add("lib,project_name,urlAndPathAndTitle");
                vdArrayGroup.add("lib,project_name,is_first_day,urlAndPathAndTitle");
                vdArrayGroup.add("lib,project_name,is_first_day,country,urlAndPathAndTitle");
                vdArrayGroup.add("lib,project_name,country,urlAndPathAndTitle");
                vdArrayGroup.add("lib,project_name,country,province,urlAndPathAndTitle");
                vdArrayGroup.add("project_name,is_first_day,urlAndPathAndTitle");
                vdArrayGroup.add("project_name,is_first_day,country,urlAndPathAndTitle");
                vdArrayGroup.add("project_name,is_first_day,country,province,urlAndPathAndTitle");
                vdArrayGroup.add("project_name,country,urlAndPathAndTitle");
                vdArrayGroup.add("project_name,country,province,urlAndPathAndTitle");
                vdArrayGroup.add("lib,project_name,is_first_day,country,province");
                vdArrayGroup.add("project_name");
                vdArrayGroup.add("lib,project_name");
                vdArrayGroup.add("lib,project_name,is_first_day");
                vdArrayGroup.add("lib,project_name,is_first_day,country");
                vdArrayGroup.add("lib,project_name,country");
                vdArrayGroup.add("lib,project_name,country,province");
                vdArrayGroup.add("project_name,is_first_day");
                vdArrayGroup.add("project_name,is_first_day,country");
                vdArrayGroup.add("project_name,is_first_day,country,province");
                vdArrayGroup.add("project_name,country");
                vdArrayGroup.add("project_name,country,province");

                List<String> vdTableAlias = new ArrayList<>();
                vdTableAlias.add("lib, project_name, is_first_day, country, province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, 'all' AS is_first_day, 'all' AS country, 'all' AS province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, 'all' AS is_first_day, 'all' AS country, 'all' AS province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, is_first_day, 'all' AS country, 'all' AS province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, is_first_day, country, 'all' AS province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, 'all' AS is_first_day, country, 'all' AS province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, 'all' AS is_first_day, country, province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, is_first_day, 'all' AS country, 'all' AS province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, is_first_day, country, 'all' AS province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, is_first_day, country, province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, 'all' AS is_first_day, country, 'all' AS province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, 'all' AS is_first_day, country, province, array(url,url_path,title) AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, is_first_day, country, province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, 'all' AS is_first_day, 'all' AS country, 'all' AS province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, 'all' AS is_first_day, 'all' AS country, 'all' AS province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, is_first_day, 'all' AS country, 'all' AS province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, is_first_day, country, 'all' AS province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, 'all' AS is_first_day, country, 'all' AS province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("lib, project_name, 'all' AS is_first_day, country, province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, is_first_day, 'all' AS country, 'all' AS province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, is_first_day, country, 'all' AS province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, is_first_day, country, province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, 'all' AS is_first_day, country, 'all' AS province, ['all','all','all'] AS urlAndPathAndTitle");
                vdTableAlias.add("'all' AS lib, project_name, 'all' AS is_first_day, country, province, ['all','all','all'] AS urlAndPathAndTitle");

                long l = System.currentTimeMillis();
                for (int i = 0; i < vdArrayGroup.size(); i++) {
                    String tempSql = sql;
                    tempSql = tempSql.replace("${array_group}", vdArrayGroup.get(i));
                    tempSql = tempSql.replace("${table_alias}", vdTableAlias.get(i));
                    if (logger.isDebugEnabled()) {
                        logger.debug(tempSql);
                    }
                    clickHouseJdbcTemplate.execute(tempSql);
                }
                logger.info(" calc {} {} insert token {}", script_name, statDate, System.currentTimeMillis() - l);
            }

            long l = System.currentTimeMillis();
            if (setting.isClusterClickhouse()) {
                clickHouseJdbcTemplate.execute("optimize table " + setting.getLogDb() + ".visituri_detail_bydate_local on cluster bigdata  FINAL SETTINGS optimize_skip_merged_partitions=1");
            } else {
                clickHouseJdbcTemplate.execute("optimize table " + setting.getLogDb() + ".visituri_detail_bydate FINAL SETTINGS optimize_skip_merged_partitions=1");
            }

            logger.info(" calc {} optimize token {}", "visituri_detail_bydate", (System.currentTimeMillis() - l));

        } catch (Exception ex) {
            logger.error("calScript visituri_detail_bydate error ", ex);
        }
    }
}
