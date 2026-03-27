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

package com.zcunsoft.daemons;

import com.zcunsoft.handlers.ConstsDataHolder;
import com.zcunsoft.services.IInitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;

/**
 * 初始化数据库.
 */
@Component
public class InitProcessBoss {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private IInitService initService;

    /**
     * 缓存实例.
     */
    @Resource
    private ConstsDataHolder constsDataHolder;

    /**
     * The Thread.
     */
    Thread thread = null;

    /**
     * The Running.
     */
    boolean running = false;

    /**
     * Start.
     */
    @PostConstruct
    public void start() {

        running = true;

        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                work();
            }
        }, "InitProcessBoss");

        thread.start();
    }

    private void work() {
        while (running) {
            try {
                Thread.sleep(10000);
                /* 初始化一次 */
                if (initService.initDb()) {
                    constsDataHolder.setDbInited(true);
                    running = false;
                }
            } catch (InterruptedException e) {
                logger.error("", e);
            }
        }

    }

    /**
     * Stop.
     */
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
