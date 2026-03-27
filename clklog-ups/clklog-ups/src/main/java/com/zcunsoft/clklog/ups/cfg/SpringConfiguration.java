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

import com.zcunsoft.clklog.ups.util.CrtClkTblUtil;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
@EnableConfigurationProperties({UpsSetting.class})
public class SpringConfiguration {

    @Bean
    public CrtClkTblUtil crtClkTblUtil(UpsSetting upsSetting,@Qualifier("clickhouseDataSource") DataSource dataSource){
      return new CrtClkTblUtil(upsSetting,dataSource);
    }

    @Bean
    public OpenAPI springShopOpenAPI(UpsSetting upsSetting) {
        return new OpenAPI()
                // 接口文档标题
                .info(new Info().title("ClkLog UPS API")
                        // 接口文档简介
                        .description("ClkLog UPS API")
                        // 接口文档版本
                        .version("v1.0")
                        // 开发者联系方式
                        .contact(new Contact().name("ClkLog")));
    }
}
