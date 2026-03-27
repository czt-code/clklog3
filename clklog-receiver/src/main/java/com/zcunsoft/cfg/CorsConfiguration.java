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


package com.zcunsoft.cfg;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;


/**
 * 跨域配置.
 */
@Configuration
public class CorsConfiguration implements WebMvcConfigurer {

    /**
     * 服务配置.
     */
    @Resource
    ReceiverSetting serverSettings;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**").allowedOriginPatterns(serverSettings.getAccessControlAllowOriginPatterns()).allowedMethods("POST", "GET", "OPTIONS")
                .allowedHeaders("x-requested-with", "accept", "authorization", "content-type")
                .exposedHeaders("access-control-allow-headers", "access-control-allow-methods",
                        "access-control-allow-origin", "access-control-max-age", "X-Frame-Options")
                .allowCredentials(true).maxAge(3600);
    }

}
