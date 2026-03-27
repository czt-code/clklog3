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

package com.zcunsoft.clklog.sql.enums;

/**
 * 属性类型
 */
public enum AttrDataType {
	STRING("文本", "STRING", "String"), NUMBER("数值", "NUMBER", "Float64"), DATETIME("时间", "DATETIME", "DateTime"),
	BOOL("是否", "BOOL", "Bool"), LIST("数组", "LIST", "");

	/**
	 * 枚举值.
	 */
	private final String value;

	private final String name;

	private final String dbType;

	/**
	 * 初始化.
	 *
	 * @param value the value
	 */

	AttrDataType(String name, String value, String dbType) {
		this.name = name;
		this.value = value;
		this.dbType = dbType;
	}

	/**
	 * 根据name,返回相应的枚举.
	 *
	 * @param name 枚举值
	 * @return 枚举
	 */
	public static AttrDataType parse(String name) {
		for (AttrDataType codeValue : values()) {
			if (codeValue.value.equalsIgnoreCase(name) || codeValue.name.equalsIgnoreCase(name)) {
				return codeValue;
			}
		}
		return null;
	}

	public static String getName(String name) {
		AttrDataType libType = parse(name);
		return libType != null ? libType.getName() : name;
	}

	/**
	 * 获取枚举值.
	 *
	 * @return 枚举值
	 */
	public String getValue() {
		return value;
	}

	public String getName() {
		return name;
	}

	public String getDbType() {
		return dbType;
	}
}
