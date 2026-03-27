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

package com.zcunsoft.clklog.manage.utils;

import java.io.File;
import java.io.FilenameFilter;

/**
 * 文件后缀过滤器.
 */
public class ExtensionFilter implements FilenameFilter {

	/**
	 * 后缀名.
	 */
	String ext;

	/**
	 * Instantiates a new Extension filter.
	 *
	 * @param ext the ext
	 */
	public ExtensionFilter(String ext) {
		this.ext = "." + ext;
	}

	@Override
	public boolean accept(File dir, String name) {
		return name.endsWith(ext);
	}
}
