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

package com.zcunsoft.clklog.api.cfg;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.zcunsoft.clklog.sql.utils.ConcreteEventStorage;
import com.zcunsoft.clklog.sql.utils.EventStorage;
import com.zcunsoft.clklog.sql.utils.JsonEventStorage;

/**
 * clklog实现配置
 * 
 * @author cheng
 *
 */
@Configuration
public class ClklogConfiguration {

	/**
	 * 事件属性存储方式
	 * 
	 * @return
	 */
	@Value("${clklog-api.event-storage-implementation}")
	private String eventStorageImplementation;

	/**
	 * 事件属性sql表达
	 * 
	 * @return
	 */
	@Bean
	public EventStorage eventStorage() {
		if ("json".equalsIgnoreCase(eventStorageImplementation)) {
			return new JsonEventStorage();
		} else {
			return new ConcreteEventStorage();
		}
	}

}
