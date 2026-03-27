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

import com.zcunsoft.cfg.ReceiverSetting;
import com.zcunsoft.handlers.ConstsDataHolder;
import com.zcunsoft.model.RawMessage;
import com.zcunsoft.services.IReceiveService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;

/**
 * 日志接收处理.
 */
@Component
public class LogReceiveProcessBoss {
    /**
     * 日志工具.
     */
    private final Logger logger = LogManager.getLogger(this.getClass());

    /**
     * 缓存实例.
     */
    @Resource
    private ConstsDataHolder constsDataHolder;

    /**
     * 接收服务配置.
     */
    @Resource
    private ReceiverSetting serverSettings;

    /**
     * 接收服务.
     */
    @Resource
    private IReceiveService ireceiveService;

    /**
     * 处理线程.
     */
    List<Thread> threadList = null;

    /**
     * 线程运行开关.
     */
    boolean running = false;

    /**
     * 启动处理线程.
     */
    @PostConstruct
    public void start() {
        threadList = new ArrayList<Thread>();
        if (serverSettings.getThreadCount() > 0) {
            running = true;
            /* 启动thread-count个处理线程 */
            for (int i = 0; i < serverSettings.getThreadCount(); i++) {
                int threadId = i;
                Thread thread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        work(threadId);
                    }
                }, "LogReceiveProcess-" + String.valueOf(i));

                thread.start();
                threadList.add(thread);
            }
        }
    }

    /**
     * Work.
     *
     * @param threadId the thread id
     */
    private void work(int threadId) {
        while (running) {
            BlockingQueue<RawMessage> queueForLog = constsDataHolder.getLogQueue();

            /* 阻塞方式出列日志*/
            RawMessage log;
            try {
                log = queueForLog.take();
            } catch (InterruptedException e) {
                return;
            }

            int count = 0;
            List<RawMessage> logList = new ArrayList<RawMessage>();
            logList.add(log);
            count++;

            while (running) {
                try {
                    /* 出列日志*/
                    log = queueForLog.poll();
                    if (log != null) {
                        logList.add(log);
                        count++;
                    } else {
                        break;
                    }
                    /*出列数达到serverSettings.getHandleBatchSize()时，处理日志，处理完，count清零，重新计数再处理*/
                    if (count >= serverSettings.getHandleBatchSize()) {
                        handle(logList);
                        count = 0;
                        logList.clear();
                    }
                } catch (Exception ex) {
                    count = 0;
                    logList.clear();
                    logger.error("handle err ", ex);
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                    }
                }
            }
            /*处理出列数未达到serverSettings.getBatchSize()数量的日志*/
            if (count > 0) {
                try {
                    handle(logList);
                    logList.clear();
                } catch (Exception ex) {
                    logList.clear();
                    logger.error("handle err ", ex);
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                    }
                }
            }
        }
    }

    /**
     * 处理日志.
     *
     * @param logList 日志信息列表
     */
    private void handle(List<RawMessage> logList) {
        /* 标准模式,数据入库kafka */
        ireceiveService.enqueueKafka(logList);
    }


    /**
     * 停止线程.
     */
    @PreDestroy
    public void stop() {
        running = false;
        for (Thread thread : threadList) {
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
}
