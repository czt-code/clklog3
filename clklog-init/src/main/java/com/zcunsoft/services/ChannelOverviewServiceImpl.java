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


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zcunsoft.cfg.InitSetting;
import com.zcunsoft.models.CalcRecord;
import com.zcunsoft.util.IOUtil;
import com.zcunsoft.util.TimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;


/**
 * 计算渠道概览服务.
 */
@Service
public class ChannelOverviewServiceImpl implements IChannelOverviewService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final JdbcTemplate clickHouseJdbcTemplate;

    private final InitSetting setting;

    private final ThreadLocal<DateFormat> yMdFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));

    private final ThreadLocal<DateFormat> yMdHmsFORMAT = ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    private final ICommonService commonService;

    /**
     * Instantiates a new user trend service.
     *
     * @param clickHouseJdbcTemplate the click house jdbc template
     * @param setting                the setting
     */
    public ChannelOverviewServiceImpl(JdbcTemplate clickHouseJdbcTemplate, InitSetting setting, ICommonService commonService) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.setting = setting;
        this.commonService = commonService;
    }

    @Override
    public void calChannelOverviewScript() {
        String script_name = "channel_overview";
        try {
            /* 读取上次计算情况 */
            HashMap<String, CalcRecord> calcRecordHashMap = null;
            String calcRecordFilePath = System.getProperty("user.dir") + File.separator + "stat_record" + File.separator
                    + "channel_overview.txt";
            String statRecord = IOUtil.readFile(calcRecordFilePath);
            if (statRecord != null && !statRecord.trim().isEmpty()) {
                TypeReference<HashMap<String, CalcRecord>> htCalRecordTypeReference = new TypeReference<HashMap<String, CalcRecord>>() {
                };
                ObjectMapper objectMapper = new ObjectMapper();
                calcRecordHashMap = objectMapper.readValue(statRecord, htCalRecordTypeReference);
            } else {
                calcRecordHashMap = new HashMap<>();
            }

            String rawSql = IOUtil.readFile(commonService.getScriptsPath() + script_name + ".sql");
            if (!rawSql.isEmpty()) {
                List<String> timeTypeList = new ArrayList<>(Arrays.asList("currentWeek",
                        "previousWeek", "currentMonth", "previousMonth", "currentYear", "previousYear", "all"));

                List<String> needToCheckToCalc = new ArrayList<>(Arrays.asList(
                        "previousWeek", "previousMonth", "previousYear"));

                for (String timeType : timeTypeList) {
                    long endTimeTs = TimeUtils.getEndTimeTs(setting.getStatInterval(), setting.getCalcDateScope());
                    long[] firstAndEnds = TimeUtils.getCurrentTimeUtils(timeType, new Timestamp(endTimeTs), setting.getSystemStartDate());
                    long end = firstAndEnds[1];
                    if (end > endTimeTs) {
                        end = endTimeTs;
                    }
                    String startTime = this.yMdFORMAT.get().format(firstAndEnds[0]);
                    String endTime = this.yMdFORMAT.get().format(end);

                    String timeScope = startTime + " " + endTime;
                    if ("all".equalsIgnoreCase(timeType)) {
                        timeScope = endTime;
                    }
                    /* "previousWeek", "previousMonth", "previousYear" 这三种情况,如果timeScope不同才再次计算  */
                    boolean needToCalc = true;
                    if (calcRecordHashMap.containsKey(timeType)) {
                        CalcRecord calcRecord = calcRecordHashMap.get(timeType);
                        if (needToCheckToCalc.contains(timeType)) {
                            if (calcRecord.getTypeValue().equalsIgnoreCase(timeScope)) {
                                needToCalc = false;
                            }
                        }
                    }

                    if (needToCalc) {
                        String sql = commonService.buildSqlByReplaceParam(rawSql, startTime, endTime);
                        sql = sql.replaceAll(":time_type", timeType);
                        sql = sql.replaceAll(":time_scope", timeScope);
                        if (logger.isDebugEnabled()) {
                            logger.debug(sql);
                        }
                        long l = System.currentTimeMillis();
                        clickHouseJdbcTemplate.execute(sql);

                        logger.info(" calc {} {} {} insert token {}", script_name, timeType, timeScope, System.currentTimeMillis() - l);

                        /*计算成功,则记录情况 */
                        CalcRecord calcRecord = null;
                        if (calcRecordHashMap.containsKey(timeType)) {
                            calcRecord = calcRecordHashMap.get(timeType);
                        } else {
                            calcRecord = new CalcRecord();
                        }
                        calcRecord.setType(timeType);
                        calcRecord.setScriptName(script_name);
                        calcRecord.setTypeValue(timeScope);
                        calcRecord.setCalcTime(yMdHmsFORMAT.get().format(new Timestamp(System.currentTimeMillis())));
                        calcRecordHashMap.put(timeType, calcRecord);
                    }
                }
                long l = System.currentTimeMillis();
                if (setting.isClusterClickhouse()) {
                    clickHouseJdbcTemplate.execute("optimize table " + setting.getLogDb() + "." + script_name + "_local on cluster bigdata  FINAL SETTINGS optimize_skip_merged_partitions=1");
                } else {
                    clickHouseJdbcTemplate.execute("optimize table " + setting.getLogDb() + "." + script_name + " FINAL SETTINGS optimize_skip_merged_partitions=1");
                }

                logger.info(" calc {} optimize token {}", script_name, (System.currentTimeMillis() - l));

                /*计算情况存文件 */
                ObjectMapper objectMapper = new ObjectMapper();
                statRecord = objectMapper.writeValueAsString(calcRecordHashMap);
                IOUtil.writeFileLocal(calcRecordFilePath, statRecord);
            }
        } catch (Exception ex) {
            logger.error("calScript " + script_name + " error ", ex);
        }
    }

}
