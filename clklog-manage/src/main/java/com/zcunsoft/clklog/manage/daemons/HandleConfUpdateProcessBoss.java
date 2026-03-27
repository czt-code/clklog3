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

package com.zcunsoft.clklog.manage.daemons;

import com.zcunsoft.clklog.manage.services.IConfUpdateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;


@Component
public class HandleConfUpdateProcessBoss {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private IConfUpdateService confUpdateService;

    private Thread thread = null;

    private volatile boolean running;

    @PostConstruct
    public void start() {
        running = true;
        thread = new Thread(new Runnable() {
            @Override
            public void run() {
                work();
            }
        }, "HandleConfUpdateProcessBoss");

        thread.start();
    }

    private void work() {
        while (running) {
            try {
                confUpdateService.handleConfUpdate();
            } catch (Exception e) {
                logger.error("", e);
            }
            try {
                Thread.sleep(5000);
            } catch (InterruptedException ex) {

            }
        }
    }

    @PreDestroy
    public void stop() {
        running = false;
        thread.interrupt();
        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        if (logger.isInfoEnabled()) {
            logger.info(thread.getName() + " stopping...");
        }
    }
}
