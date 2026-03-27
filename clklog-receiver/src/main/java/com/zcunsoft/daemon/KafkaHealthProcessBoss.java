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

package com.zcunsoft.daemon;

import com.zcunsoft.services.IReceiveService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;

/**
 * 检测Kafka状态.
 */
@Component
public class KafkaHealthProcessBoss {
    /**
     * 日志工具.
     */
    private final Logger logger = LogManager.getLogger(this.getClass());


    /**
     * 接收服务.
     */
    @Resource
    private IReceiveService ireceiveService;

    /**
     * 处理线程.
     */
    Thread thread = null;

    /**
     * 线程运行开关.
     */
    boolean running = false;

    /**
     * 启动处理线程.
     */
    @PostConstruct
    public void start() {

        running = true;
        thread = new Thread(new Runnable() {
            @Override
            public void run() {
                work();
            }
        }, "KafkaHealthProcess");

        thread.start();

    }

    /**
     * Work.
     */
    private void work() {
        while (running) {
            ireceiveService.checkKafkaHealth();

            try {
                Thread.sleep(60000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }


    /**
     * 停止线程.
     */
    @PreDestroy
    public void stop() {
        running = false;

        thread.interrupt();
        try {
            thread.join();
        } catch (InterruptedException e) {
            logger.error("interrupt error", e);
        }

        if (logger.isInfoEnabled()) {
            logger.info(thread.getName() + " stopping...");
        }
    }
}
