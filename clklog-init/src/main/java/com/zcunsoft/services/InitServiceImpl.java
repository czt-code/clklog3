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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.UUID;


/**
 * 初始化服务.
 */
@Service
public class InitServiceImpl implements IInitService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final JdbcTemplate clickHouseJdbcTemplate;

    private final InitSetting setting;

    private final ICommonService commonService;

    private final IVisitorTrendService visitorTrendService;

    private final IUserTrendService userTrendService;

    private final IVisituriDetailBydateService visituriDetailBydateService;

    private final IChannelOverviewService channelOverviewService;

    private final INormalScriptService normalScriptService;


    /**
     * Instantiates a new Init service.
     *
     * @param clickHouseJdbcTemplate the click house jdbc template
     * @param setting                the setting
     */
    public InitServiceImpl(JdbcTemplate clickHouseJdbcTemplate, InitSetting setting, ICommonService commonService
            , IVisitorTrendService visitorTrendService, IUserTrendService userTrendService, IVisituriDetailBydateService visituriDetailBydateService
            , IChannelOverviewService channelOverviewService, INormalScriptService normalScriptService) {
        this.clickHouseJdbcTemplate = clickHouseJdbcTemplate;
        this.setting = setting;
        this.commonService = commonService;
        this.visitorTrendService = visitorTrendService;
        this.userTrendService = userTrendService;
        this.visituriDetailBydateService = visituriDetailBydateService;
        this.channelOverviewService = channelOverviewService;
        this.normalScriptService = normalScriptService;
    }

    @Override
    public boolean initDb() {
        boolean isOk = false;

        for (String tableType : setting.getScriptInitTableTypes()) {
            try {
                String sql = "";
                String initTablePath = commonService.getScriptsInitPath() + File.separator + tableType + File.separator;
                if (setting.isClusterClickhouse()) {
                    sql = IOUtil.readFile(initTablePath + "cluster_init.sql");
                } else {
                    sql = IOUtil.readFile(initTablePath + "init.sql");
                }
                sql = sql.replace("${CLKLOG_LOG_DB}", setting.getLogDb());
                sql = sql.replace("${MYSQL_HOST}", setting.getMysqlHost());
                sql = sql.replace("${MYSQL_DB}", setting.getMysqlDb());
                sql = sql.replace("${MYSQL_USERNAME}", setting.getMysqlUserName());
                sql = sql.replace("${MYSQL_PASSWORD}", setting.getMysqlPassword());
                clickHouseJdbcTemplate.execute(sql);
                isOk = true;
            } catch (Exception ex) {
                logger.error("initDb {} error ", ex, tableType);
                isOk = false;
                break;
            }
        }
        return isOk;
    }

    @Override
    public boolean calcHistory() {
        boolean isOk = false;

        try {
            Timestamp statStartDate = null;
            Timestamp statEndDate = null;
            if (!setting.getCalcDateScope().get(0).equalsIgnoreCase("-")) {
                statStartDate = Timestamp.valueOf(setting.getCalcDateScope().get(0) + " 00:00:00");
            }
            if (!setting.getCalcDateScope().get(1).equalsIgnoreCase("-")) {
                statEndDate = Timestamp.valueOf(setting.getCalcDateScope().get(1) + " 00:00:00");
            }
            if (statStartDate != null && statEndDate != null) {
                /*计算statStartDate到statEndDate的日期范围的历史数据，每天依次执行统计脚本 */
                Timestamp tmpTime = statStartDate;
                SimpleDateFormat yMd = new SimpleDateFormat("yyyy-MM-dd");
                do {
                    setting.getCalcDateScope().set(1, yMd.format(tmpTime));
                    runOnceRound();
                    tmpTime = new Timestamp(tmpTime.getTime() + 86400000L);
                } while (tmpTime.getTime() <= statEndDate.getTime());
            }

            isOk = true;
        } catch (Exception ex) {
            logger.error("initDb error ", ex);
        }

        return isOk;
    }

    @Override
    public void runOnceRound() {
        logger.info(UUID.randomUUID() + " start ");
        long now = System.currentTimeMillis();
        for (String item : setting.getQuartz()) {
            calScript(item.split(",", -1)[0]);
            try {
                Thread.sleep(setting.getSleepMillisecAfterOneScript());
            } catch (InterruptedException e) {
                logger.error("", e);
            }
        }
        logger.info(UUID.randomUUID() + " end, token {}ms", (System.currentTimeMillis() - now));
    }

    private void calScript(String script_name) {
        try {
            if (script_name.equalsIgnoreCase("channel_overview")) {
                channelOverviewService.calChannelOverviewScript();
            } else if (script_name.equalsIgnoreCase("visitor_trend")) {
                visitorTrendService.calVisitorTrendScript();
            } else if (script_name.equalsIgnoreCase("user_trend")) {
                userTrendService.calUserTrendScript();
            } else if (script_name.equalsIgnoreCase("visituri_detail_bydate")) {
                visituriDetailBydateService.calVisituriDetailBydateScript();
            } else {
                normalScriptService.calNormalScript(script_name);
            }
        } catch (Exception ex) {
            logger.error("calScript " + script_name + " error ", ex);
        }
    }
}
