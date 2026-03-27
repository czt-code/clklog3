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

package com.zcunsoft.clklog.manage.models.metaevent;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.zcunsoft.clklog.manage.handlers.Channel;
import com.zcunsoft.clklog.manage.handlers.PropertyDataType;

import lombok.Data;

/**
 * 元事件导入信息
 */
@Data
public class ImportMetaEvent {
	/**
	 * 事件编号
	 */
	@ExcelProperty(value = "事件编号", index = 0)
	@ColumnWidth(20)
	private Integer eventOrderNum;

	/**
	 * 事件名称
	 */
	@ExcelProperty(value = "事件英文变量名(必填)", index = 1)
	@ColumnWidth(20)
	@NotNull(message = "事件名称必填")
	@Pattern(regexp = "^[$a-zA-Z][a-zA-Z0-9_]*[^_]$", message = "只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾")
	private String eventName;

	/**
	 * 事件显示名
	 */
	@ExcelProperty(value = "事件显示名(必填)", index = 2)
	@ColumnWidth(20)
	@NotNull(message = "事件显示名称必填")
	private String eventDisplayName;

	/**
	 * 属性名称
	 */
	@ExcelProperty(value = "属性英文变量名(必填)", index = 3)
	@ColumnWidth(20)
	@NotNull(message = "属性名称必填")
	@Pattern(regexp = "^[$a-zA-Z][a-zA-Z0-9_]*[^_]$", message = "只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾")
	private String propertyName;

	/**
	 * 属性显示名称
	 */
	@ExcelProperty(value = "属性显示名(必填)", index = 4)
	@ColumnWidth(20)
	@NotNull(message = "属性显示名称必填")
	private String propertyDisplayName;

	/**
	 * 数据类型
	 */
	@ExcelProperty(value = "数据类型(必填)", index = 5)
	@ColumnWidth(20)
	@PropertyDataType
	private String propertyDataType;

	/**
	 * 属性值示例或说明
	 */
	@ExcelProperty(value = "属性值示例或说明", index = 6)
	@ColumnWidth(20)
	private String propertyRemark;

	/**
	 * 应埋点平台
	 */
	@ExcelProperty(value = "应埋点平台", index = 7)
	@ColumnWidth(20)
	@Channel
	private String eventChannel;

	/**
	 * 触发时机
	 */
	@ExcelProperty(value = "触发时机", index = 8)
	@ColumnWidth(20)
	private String eventTriggerOpportunity;

}
