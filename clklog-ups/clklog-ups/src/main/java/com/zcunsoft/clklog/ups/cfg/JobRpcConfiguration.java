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

package com.zcunsoft.clklog.ups.cfg;

import com.zcunsoft.clklog.ups.rpc.JobRpcScheduled;
import com.zcunsoft.clklog.ups.rpc.JobRpcService;
import com.zcunsoft.clklog.ups.rpc.JobRpcServiceImpl;
import com.zcunsoft.clklog.ups.rpc.cfg.JobRpcConfig;
import com.zcunsoft.clklog.ups.services.JobRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
@EnableScheduling
@EnableConfigurationProperties({JobRpcConfig.class})
public class JobRpcConfiguration {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.setConnectTimeout(Duration.ofSeconds(10))
                .setReadTimeout(Duration.ofSeconds(10)).build();
    }

    @Bean
    public JobRpcService jobRpcService(JobRpcConfig jobRpcConfig,JobRunner jobRunner,RestTemplate restTemplate,  StringRedisTemplate stringRedisTemplate){
        return new JobRpcServiceImpl(jobRpcConfig,jobRunner,restTemplate,stringRedisTemplate);
    }

    @Bean
    public JobRpcScheduled jobRpcScheduled(JobRpcService jobRpcService) {
      return new JobRpcScheduled(jobRpcService);
    }


}
