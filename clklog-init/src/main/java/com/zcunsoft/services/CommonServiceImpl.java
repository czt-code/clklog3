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


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zcunsoft.cfg.InitSetting;
import com.zcunsoft.models.CalcRecord;
import com.zcunsoft.util.IOUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;

/**
 * 通用服务.
 */
@Service
public class CommonServiceImpl implements ICommonService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final InitSetting setting;

    public CommonServiceImpl(InitSetting setting) {
        this.setting = setting;
    }


    /**
     * 获取资源路径
     *
     * @return 资源路径
     */
    @Override
    public String getResourcePath() {
        if (setting.getResourcePath() == null || setting.getResourcePath().trim().isEmpty()) {
            return System.getProperty("user.dir");
        } else {
            return setting.getResourcePath();
        }
    }

    @Override
    public String getScriptsPath() {
        String scriptPath = setting.getScriptPath();
        if (scriptPath == null || scriptPath.trim().isEmpty()) {
            scriptPath = "scripts";
        }
        return getResourcePath() + File.separator + scriptPath + File.separator;
    }

    @Override
    public String buildSqlByReplaceParam(String rawSql, String startTime, String endTime) {
        String sql = rawSql;
        sql = sql.replace("${CLKLOG_LOG_DB}", setting.getLogDb());
        sql = sql.replaceAll(":cal_date", startTime);
        sql = sql.replaceAll(":previous_date", endTime);
        return sql;
    }


    /**
     * 获取脚本执行记录
     *
     * @param script_name 脚本名
     * @return {@link CalcRecord }
     */
    @Override
    public CalcRecord getCalcRecord(String script_name) {
        String calcRecordFilePath = System.getProperty("user.dir") + File.separator + "stat_record" + File.separator
                + script_name + ".txt";
        CalcRecord calcRecord = null;
        String statRecord = IOUtil.readFile(calcRecordFilePath);
        if (statRecord != null && !statRecord.trim().isEmpty()) {
            TypeReference<CalcRecord> htCalRecordTypeReference = new TypeReference<CalcRecord>() {
            };
            ObjectMapper objectMapper = new ObjectMapper();
            try {
                calcRecord = objectMapper.readValue(statRecord, htCalRecordTypeReference);
            } catch (JsonProcessingException e) {
                logger.error("commonService.getCalcRecord error ", e);
            }
        } else {
            calcRecord = new CalcRecord();
        }
        return calcRecord;
    }

    /**
     * 保存执行记录到文件
     *
     * @param calcRecord 执行记录
     */
    @Override
    public void saveCalcRecord(CalcRecord calcRecord) {
        String calcRecordFilePath = System.getProperty("user.dir") + File.separator + "stat_record" + File.separator
                + calcRecord.getScriptName() + ".txt";
        ObjectMapper objectMapper = new ObjectMapper();
        String statRecord = null;
        try {
            statRecord = objectMapper.writeValueAsString(calcRecord);
        } catch (JsonProcessingException e) {
            logger.error("commonService.saveCalcRecord error ", e);
        }
        IOUtil.writeFileLocal(calcRecordFilePath, statRecord);
    }

    @Override
    public String getScriptsInitPath() {
        String scriptPath = setting.getScriptInitPath();
        if (scriptPath == null || scriptPath.trim().isEmpty()) {
            scriptPath = "scripts_init";
        }
        return getResourcePath() + File.separator + scriptPath + File.separator;
    }
}
