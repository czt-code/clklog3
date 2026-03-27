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

package com.zcunsoft.clklog.processing.services;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


/**
 * 定时加载缓存.
 */
@RequiredArgsConstructor
@Component
public class ReloadConfigService {

    /**
     * 加载间隔.
     */
    private final int loopSpan = 30000;

    /**
     * 接收服务.
     */
    private final IProcessService processService;

    /**
     * 加载城市信息.
     */
    @Scheduled(fixedDelay = loopSpan)
    public void loadCity() {
        processService.loadCity();
    }

    /**
     * 加载项目配置信息.
     */
    @Scheduled(fixedDelay = loopSpan)
    public void loadProjectSetting() {
        processService.loadProjectSetting();
    }

    /**
     * 加载事件信息.
     */
    @Scheduled(fixedDelay = loopSpan)
    public void loadEventSetting() {
        processService.loadEventSetting();
    }

    /**
     * 加载用户属性信息.
     */
    @Scheduled(fixedDelay = loopSpan)
    public void loadUserPropertySetting() {
        processService.loadUserPropertySetting();
    }

    /**
     * 加载手机型号品牌信息.
     */
    @Scheduled(fixedDelay = loopSpan)
    public void loadPhoneModelBrand() {
        processService.loadPhoneModelBrand();
    }
}
