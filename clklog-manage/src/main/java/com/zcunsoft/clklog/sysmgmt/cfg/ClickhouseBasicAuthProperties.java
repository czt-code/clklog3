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

package com.zcunsoft.clklog.sysmgmt.cfg;

import java.util.Base64;
import java.util.Objects;

import org.springframework.boot.context.properties.ConfigurationProperties;

import io.netty.handler.codec.base64.Base64Encoder;

/**
 * Clickhouse访问认证配置项
 */
@ConfigurationProperties("spring.datasource.clickhouse")
public class ClickhouseBasicAuthProperties {

	private String readonlyUserName;

	private String readonlyPassword;

	public String getReadonlyPassword() {
		return readonlyPassword;
	}

	public void setReadonlyPassword(String readonlyPassword) {
		this.readonlyPassword = readonlyPassword;
	}

	public String getReadonlyUserName() {
		return readonlyUserName;
	}

	public void setReadonlyUserName(String readonlyUserName) {
		this.readonlyUserName = readonlyUserName;
	}

	private String readonlyAuth;

	public String getReadOnlyAuth() {
		if (Objects.isNull(readonlyAuth)) {
			readonlyAuth = new String(
					Base64.getEncoder().encode((readonlyUserName + ":" + readonlyPassword).getBytes()));
		}
		return readonlyAuth;
	}

}
