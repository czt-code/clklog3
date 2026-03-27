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

package com.zcunsoft.clklog.manage.models.normalproperty;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.zcunsoft.clklog.manage.commons.PropertyType;
import com.zcunsoft.clklog.manage.entity.mysql.TblNormalProperty;
import com.zcunsoft.clklog.manage.handlers.PropertyDataType;

import lombok.Data;

/**
 * 用户属性导入模型
 *
 */
@Data
public class PropertyImportModel {
//	@ExcelProperty(value = "事件编号", index = 0)
//	@ColumnWidth(20)
//	private Integer eventOrderNum;

	@ExcelProperty(value = "类别", index = 0)
	@ColumnWidth(20)
	private String groupName;

	@ExcelProperty(value = "属性英文变量名(必填)")
	@ColumnWidth(20)
	@NotNull(message = "属性名不能为空")
	@Pattern(regexp = "^[$a-zA-Z][a-zA-Z0-9_]*[^_]$", message = "只支持英文、数字、下划线且必须以英文字母开头，不可以_结尾")
	private String name;

	@ExcelProperty(value = "属性显示名(必填)")
	@ColumnWidth(20)
	@NotNull(message = "显示名不能为空")
	private String displayName;

	@ExcelProperty(value = "数据类型(必填)")
	@ColumnWidth(20)
	@NotNull(message = "数据类型不能为空")
	@PropertyDataType
	private String dataType;

	@ExcelProperty(value = "属性值示例或说明")
	@ColumnWidth(20)
	private String remark;

	public TblNormalProperty asDomainModel(String projectName, PropertyType propertyType) {
		TblNormalProperty property = new TblNormalProperty();
//		property.setNormalPropertyId(UUID.randomUUID().toString());
		property.setType(propertyType.name());
		property.setProjectName(projectName);
		property.setDataType(this.dataType);
		property.setName(this.name);
		property.setDisplayName(this.displayName);
		property.setRemark(this.remark);
		property.setGroupName(this.groupName);
//		property.setIsPreset(addNormalPropertyRequest.getIsPreset());
//		property.setStatus("启用");
		return property;
	}

}
