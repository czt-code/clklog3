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

package com.zcunsoft.quartz;

import com.zcunsoft.cfg.InitSetting;
import com.zcunsoft.handlers.ConstsDataHolder;
import com.zcunsoft.services.IInitService;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.quartz.QuartzJobBean;

import javax.annotation.Resource;
import java.sql.Timestamp;

/**
 * 脚本Job.
 */
public class CalcScriptsJob extends QuartzJobBean {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 缓存实例.
     */
    @Resource
    private ConstsDataHolder constsDataHolder;

    @Resource
    private InitSetting setting;

    @Resource
    private IInitService initService;


    @Override
    protected void executeInternal(JobExecutionContext context) {
        if (constsDataHolder.isDbInited()) {
            Timestamp statStartDate = null;
            Timestamp statEndDate = null;
            if (!setting.getCalcDateScope().get(0).equalsIgnoreCase("-")) {
                statStartDate = Timestamp.valueOf(setting.getCalcDateScope().get(0) + " 00:00:00");
            }
            if (!setting.getCalcDateScope().get(1).equalsIgnoreCase("-")) {
                statEndDate = Timestamp.valueOf(setting.getCalcDateScope().get(1) + " 00:00:00");
            }
            if (statStartDate == null || statEndDate == null) {
                /* 依次执行统计脚本 */
                initService.runOnceRound();
            }
        }
    }
}
