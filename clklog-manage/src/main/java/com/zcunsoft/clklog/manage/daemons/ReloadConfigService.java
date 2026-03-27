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

import com.zcunsoft.clklog.manage.services.IManageService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时缓存信息.
 */
@RequiredArgsConstructor
@Component
public class ReloadConfigService {
    private final int loopSpan = 5000;

    private final IManageService manageService;

    /**
     * 缓存项目配置.
     */
    @Scheduled(fixedDelay = loopSpan)
    public void reloadProjectSetting() {
        manageService.reloadProjectSetting();
    }

    /**
     * 统计项目的日志文件和数据库表.
     */
    @Scheduled(fixedDelay = loopSpan)
    public void statByProjectName() {
        manageService.statByProjectName();
    }

    /**
     * 缓存国家中英文对照表.
     */
    @Scheduled(fixedDelay = 60000)
    public void cacheCountryEngChsMap() {
        manageService.cacheCountryEngChsMap();
    }

    /**
     * 缓存城市中英文对照表.
     */
    @Scheduled(fixedDelay = 60000)
    public void cacheCityEngChsMap() {
        manageService.cacheCityEngChsMap();
    }

    /**
     * 缓存手机型号品牌对照表.
     */
    @Scheduled(fixedDelay = 60000)
    public void cachePhoneModelBrandMap() {
        manageService.cachePhoneModelBrandMap();
    }

    /**
     * 缓存项目的事件、用户属性配置.
     */
    @Scheduled(fixedDelay = loopSpan)
    public void cacheEventAndUserPropConf() {
        manageService.cacheEventAndUserPropConf();
    }
}
