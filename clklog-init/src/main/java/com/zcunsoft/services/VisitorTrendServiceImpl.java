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
import com.zcunsoft.models.CalcRecord;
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
import java.util.Arrays;
import java.util.List;


/**
 * 计算访客趋势服务.
 */
@Service
public class VisitorTrendServiceImpl implements IVisitorTrendService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final JdbcTemplate clickHouseJdbcTemplate;

    private final InitSetting setting;

    private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    private final ThreadLocal<DateFormat> yMdHmsFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    private final ICommonService commonService;

    private final List<String> tableAlias = new ArrayList<>(Arrays.asList("'all','all','all'", "lib,'all','all'", "lib,country,'all'", "lib,country,province", "'all',country,'all'", "'all',country,province"));

    /* project_name, lib, country, province, time_scope */
    private final List<String> arrayGroup = new ArrayList<>(Arrays.asList("", ",lib", ",lib,country", ",lib,country,province", ",country", ",country,province"));

    /**
     * Instantiates a new visitor trend service.
     *
     * @param clickHouseJdbcTemplate the click house jdbc template
     * @param setting                the setting
     */
    public VisitorTrendServiceImpl(JdbcTemplate clickHouseJdbcTemplate, InitSetting setting, ICommonService commonService) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.setting = setting;
        this.commonService = commonService;
    }

    private void calVisitorTrend_Active_Day_Script() {
        String script_name = "visitor_trend_active_byday";

        try {
            String rawSql = IOUtil.readFile(commonService.getScriptsPath() + script_name + ".sql");
            if (!rawSql.isEmpty()) {
                long startTs = 1688140800000L;

                /* 读取上次计算情况 */
                CalcRecord calcRecord = commonService.getCalcRecord(script_name);
                if (calcRecord.getTypeValue() != null && !calcRecord.getTypeValue().isEmpty()) {
                    startTs = yMdFORMAT.get().parse(calcRecord.getTypeValue()).getTime();
                }

                long endTimeTs = TimeUtils.getEndTimeTs(setting.getStatInterval(), setting.getCalcDateScope());

                if (startTs > endTimeTs) {
                    startTs = endTimeTs;
                }

                String startTime = this.yMdFORMAT.get().format(startTs);
                String endTime = this.yMdFORMAT.get().format(endTimeTs);
                String timeScope = startTime + " " + endTime;

                String sql = commonService.buildSqlByReplaceParam(rawSql, startTime, endTime);

                long l = System.currentTimeMillis();
                for (int i = 0; i < arrayGroup.size(); i++) {
                    String tempSql = sql;
                    tempSql = tempSql.replace("${array_group}", arrayGroup.get(i));
                    tempSql = tempSql.replace("${table_alias}", tableAlias.get(i));
                    if (logger.isDebugEnabled()) {
                        logger.debug(tempSql);
                    }
                    clickHouseJdbcTemplate.execute(tempSql);
                }
                logger.info(" calc {} {} insert token {}", script_name, timeScope, System.currentTimeMillis() - l);

                /*计算成功,则记录情况 */
                calcRecord.setScriptName(script_name);
                calcRecord.setTypeValue(endTime);
                calcRecord.setCalcTime(yMdHmsFORMAT.get().format(new Timestamp(System.currentTimeMillis())));

                /*计算情况存文件 */
                commonService.saveCalcRecord(calcRecord);
            }
        } catch (Exception ex) {
            logger.error("calScript " + script_name + " error ", ex);
        }
    }

    private void calVisitorTrend_Active_Week_Script() {
        String script_name = "visitor_trend_active_byweek";

        try {
            String rawSql = IOUtil.readFile(commonService.getScriptsPath() + script_name + ".sql");
            if (!rawSql.isEmpty()) {
                long startTs = 1688140800000L;

                /* 读取上次计算情况 */
                CalcRecord calcRecord = commonService.getCalcRecord(script_name);
                if (calcRecord.getTypeValue() != null && !calcRecord.getTypeValue().isEmpty()) {
                    startTs = yMdFORMAT.get().parse(calcRecord.getTypeValue()).getTime();
                }

                long endTimeTs = TimeUtils.getEndTimeTs(setting.getStatInterval(), setting.getCalcDateScope());

                if (startTs > endTimeTs) {
                    startTs = endTimeTs;
                }

                /* 从一周的第一天开始计算 */
                long[] weekFrame = TimeUtils.getCurrentWeekTimeFrame(new Timestamp(startTs));
                startTs = weekFrame[0];

                String startTime = this.yMdFORMAT.get().format(startTs);
                String endTime = this.yMdFORMAT.get().format(endTimeTs);
                String timeScope = startTime + " " + endTime;

                String sql = commonService.buildSqlByReplaceParam(rawSql, startTime, endTime);

                long l = System.currentTimeMillis();
                for (int i = 0; i < arrayGroup.size(); i++) {
                    String tempSql = sql;
                    tempSql = tempSql.replace("${array_group}", arrayGroup.get(i));
                    tempSql = tempSql.replace("${table_alias}", tableAlias.get(i));
                    if (logger.isDebugEnabled()) {
                        logger.debug(tempSql);
                    }
                    clickHouseJdbcTemplate.execute(tempSql);
                }
                logger.info(" calc {} {} insert token {}", script_name, timeScope, System.currentTimeMillis() - l);

                /*计算成功,则记录情况 */
                calcRecord.setScriptName(script_name);
                calcRecord.setTypeValue(endTime);
                calcRecord.setCalcTime(yMdHmsFORMAT.get().format(new Timestamp(System.currentTimeMillis())));

                /*计算情况存文件 */
                commonService.saveCalcRecord(calcRecord);
            }
        } catch (Exception ex) {
            logger.error("calScript " + script_name + " error ", ex);
        }
    }

    private void calVisitorTrend_Active_Month_Script() {
        String script_name = "visitor_trend_active_bymonth";

        try {
            String rawSql = IOUtil.readFile(commonService.getScriptsPath() + script_name + ".sql");
            if (!rawSql.isEmpty()) {
                long startTs = 1688140800000L;

                /* 读取上次计算情况 */
                CalcRecord calcRecord = commonService.getCalcRecord(script_name);
                if (calcRecord.getTypeValue() != null && !calcRecord.getTypeValue().isEmpty()) {
                    startTs = yMdFORMAT.get().parse(calcRecord.getTypeValue()).getTime();
                }

                long endTimeTs = TimeUtils.getEndTimeTs(setting.getStatInterval(), setting.getCalcDateScope());

                if (startTs > endTimeTs) {
                    startTs = endTimeTs;
                }

                /* 从一月的第一天开始计算 */
                long[] monthFrame = TimeUtils.getCurrentMonthTimeFrame(new Timestamp(startTs));
                startTs = monthFrame[0];

                String startTime = this.yMdFORMAT.get().format(startTs);
                String endTime = this.yMdFORMAT.get().format(endTimeTs);
                String timeScope = startTime + " " + endTime;

                String sql = commonService.buildSqlByReplaceParam(rawSql, startTime, endTime);

                long l = System.currentTimeMillis();
                for (int i = 0; i < arrayGroup.size(); i++) {
                    String tempSql = sql;
                    tempSql = tempSql.replace("${array_group}", arrayGroup.get(i));
                    tempSql = tempSql.replace("${table_alias}", tableAlias.get(i));
                    if (logger.isDebugEnabled()) {
                        logger.debug(tempSql);
                    }
                    clickHouseJdbcTemplate.execute(tempSql);
                }
                logger.info(" calc {} {} insert token {}", script_name, timeScope, System.currentTimeMillis() - l);

                /*计算成功,则记录情况 */
                calcRecord.setScriptName(script_name);
                calcRecord.setTypeValue(endTime);
                calcRecord.setCalcTime(yMdHmsFORMAT.get().format(new Timestamp(System.currentTimeMillis())));

                /*计算情况存文件 */
                commonService.saveCalcRecord(calcRecord);
            }
        } catch (Exception ex) {
            logger.error("calScript " + script_name + " error ", ex);
        }
    }

    private void calVisitorTrend_Revisit_Day_Script() {
        String script_name = "visitor_trend_revisit_byday";

        try {
            String rawSql = IOUtil.readFile(commonService.getScriptsPath() + script_name + ".sql");
            if (!rawSql.isEmpty()) {
                long startTs = 1688140800000L;

                /* 读取上次计算情况 */
                CalcRecord calcRecord = commonService.getCalcRecord(script_name);
                if (calcRecord.getTypeValue() != null && !calcRecord.getTypeValue().isEmpty()) {
                    startTs = yMdFORMAT.get().parse(calcRecord.getTypeValue()).getTime();
                }

                long endTimeTs = TimeUtils.getEndTimeTs(setting.getStatInterval(), setting.getCalcDateScope());

                if (startTs > endTimeTs) {
                    startTs = endTimeTs;
                }

                String startTime = this.yMdFORMAT.get().format(startTs);
                String endTime = this.yMdFORMAT.get().format(endTimeTs);
                String timeScope = startTime + " " + endTime;

                String sql = commonService.buildSqlByReplaceParam(rawSql, startTime, endTime);

                long l = System.currentTimeMillis();
                for (int i = 0; i < arrayGroup.size(); i++) {
                    String tempSql = sql;
                    tempSql = tempSql.replace("${array_group}", arrayGroup.get(i));
                    tempSql = tempSql.replace("${table_alias}", tableAlias.get(i));
                    if (logger.isDebugEnabled()) {
                        logger.debug(tempSql);
                    }
                    clickHouseJdbcTemplate.execute(tempSql);
                }
                logger.info(" calc {} {} insert token {}", script_name, timeScope, System.currentTimeMillis() - l);

                /*计算成功,则记录情况 */
                calcRecord.setScriptName(script_name);
                calcRecord.setTypeValue(endTime);
                calcRecord.setCalcTime(yMdHmsFORMAT.get().format(new Timestamp(System.currentTimeMillis())));

                /*计算情况存文件 */
                commonService.saveCalcRecord(calcRecord);
            }
        } catch (Exception ex) {
            logger.error("calScript " + script_name + " error ", ex);
        }
    }

    private void calVisitorTrend_Revisit_Week_Script() {
        String script_name = "visitor_trend_revisit_byweek";

        try {
            String rawSql = IOUtil.readFile(commonService.getScriptsPath() + script_name + ".sql");
            if (!rawSql.isEmpty()) {
                long startTs = 1688140800000L;

                /* 读取上次计算情况 */
                CalcRecord calcRecord = commonService.getCalcRecord(script_name);
                if (calcRecord.getTypeValue() != null && !calcRecord.getTypeValue().isEmpty()) {
                    startTs = yMdFORMAT.get().parse(calcRecord.getTypeValue()).getTime();
                }

                long endTimeTs = TimeUtils.getEndTimeTs(setting.getStatInterval(), setting.getCalcDateScope());

                if (startTs > endTimeTs) {
                    startTs = endTimeTs;
                }

                /* 从一周的第一天开始计算 */
                long[] weekFrame = TimeUtils.getCurrentWeekTimeFrame(new Timestamp(startTs));
                startTs = weekFrame[0];

                String startTime = this.yMdFORMAT.get().format(startTs);
                String endTime = this.yMdFORMAT.get().format(endTimeTs);
                String timeScope = startTime + " " + endTime;

                String sql = commonService.buildSqlByReplaceParam(rawSql, startTime, endTime);

                long l = System.currentTimeMillis();
                for (int i = 0; i < arrayGroup.size(); i++) {
                    String tempSql = sql;
                    tempSql = tempSql.replace("${array_group}", arrayGroup.get(i));
                    tempSql = tempSql.replace("${table_alias}", tableAlias.get(i));
                    if (logger.isDebugEnabled()) {
                        logger.debug(tempSql);
                    }
                    clickHouseJdbcTemplate.execute(tempSql);
                }
                logger.info(" calc {} {} insert token {}", script_name, timeScope, System.currentTimeMillis() - l);

                /*计算成功,则记录情况 */
                calcRecord.setScriptName(script_name);
                calcRecord.setTypeValue(endTime);
                calcRecord.setCalcTime(yMdHmsFORMAT.get().format(new Timestamp(System.currentTimeMillis())));

                /*计算情况存文件 */
                commonService.saveCalcRecord(calcRecord);
            }
        } catch (Exception ex) {
            logger.error("calScript " + script_name + " error ", ex);
        }
    }

    private void calVisitorTrend_Revisit_Month_Script() {
        String script_name = "visitor_trend_revisit_bymonth";

        try {
            String rawSql = IOUtil.readFile(commonService.getScriptsPath() + script_name + ".sql");
            if (!rawSql.isEmpty()) {
                long startTs = 1688140800000L;

                /* 读取上次计算情况 */
                CalcRecord calcRecord = commonService.getCalcRecord(script_name);
                if (calcRecord.getTypeValue() != null && !calcRecord.getTypeValue().isEmpty()) {
                    startTs = yMdFORMAT.get().parse(calcRecord.getTypeValue()).getTime();
                }

                long endTimeTs = TimeUtils.getEndTimeTs(setting.getStatInterval(), setting.getCalcDateScope());

                if (startTs > endTimeTs) {
                    startTs = endTimeTs;
                }

                /* 从一月的第一天开始计算 */
                long[] weekFrame = TimeUtils.getCurrentMonthTimeFrame(new Timestamp(startTs));
                startTs = weekFrame[0];

                String startTime = this.yMdFORMAT.get().format(startTs);
                String endTime = this.yMdFORMAT.get().format(endTimeTs);
                String timeScope = startTime + " " + endTime;

                String sql = commonService.buildSqlByReplaceParam(rawSql, startTime, endTime);

                long l = System.currentTimeMillis();
                for (int i = 0; i < arrayGroup.size(); i++) {
                    String tempSql = sql;
                    tempSql = tempSql.replace("${array_group}", arrayGroup.get(i));
                    tempSql = tempSql.replace("${table_alias}", tableAlias.get(i));
                    if (logger.isDebugEnabled()) {
                        logger.debug(tempSql);
                    }
                    clickHouseJdbcTemplate.execute(tempSql);
                }
                logger.info(" calc {} {} insert token {}", script_name, timeScope, System.currentTimeMillis() - l);

                /*计算成功,则记录情况 */
                calcRecord.setScriptName(script_name);
                calcRecord.setTypeValue(endTime);
                calcRecord.setCalcTime(yMdHmsFORMAT.get().format(new Timestamp(System.currentTimeMillis())));

                /*计算情况存文件 */
                commonService.saveCalcRecord(calcRecord);
            }
        } catch (Exception ex) {
            logger.error("calScript " + script_name + " error ", ex);
        }
    }

    @Override
    public void calVisitorTrendScript() {
        calVisitorTrend_Active_Day_Script();
        calVisitorTrend_Active_Week_Script();
        calVisitorTrend_Active_Month_Script();
        calVisitorTrend_Revisit_Day_Script();
        calVisitorTrend_Revisit_Week_Script();
        calVisitorTrend_Revisit_Month_Script();
        try {
            long l = System.currentTimeMillis();
            if (setting.isClusterClickhouse()) {
                clickHouseJdbcTemplate.execute("optimize table " + setting.getLogDb() + ".visitor_trend_local on cluster bigdata  FINAL SETTINGS optimize_skip_merged_partitions=1");
            } else {
                clickHouseJdbcTemplate.execute("optimize table " + setting.getLogDb() + ".visitor_trend FINAL SETTINGS optimize_skip_merged_partitions=1");
            }

            logger.info(" calc {} optimize token {}", "visitor_trend", (System.currentTimeMillis() - l));

        } catch (Exception ex) {
            logger.error("calScript visitor_trend error ", ex);
        }
    }

}
