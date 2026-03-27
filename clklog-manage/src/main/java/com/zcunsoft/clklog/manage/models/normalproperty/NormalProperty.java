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

/**
 *
 */
package com.zcunsoft.clklog.manage.models.normalproperty;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zcunsoft.clklog.manage.entity.mysql.TblNormalProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

/**
 * 基本属性
 */
@Data
@NoArgsConstructor
public class NormalProperty {

	/**
	 * 基本属性ID
	 */
	@Schema(description = "基本属性ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "eb029af8-0e24-47d4-b992-3b5284ce4fc8")
	private String normalPropertyId;

	/**
	 * 项目编码
	 */
	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "clklog")
	private String projectName;

	/**
	 * 属性名称
	 */
	@Schema(description = "属性名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "test")
	private String name;

	/**
	 * 属性显示名称
	 */
	@Schema(description = "属性显示名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
	private String displayName;

	/**
	 * 是否预设
	 */
	@Schema(description = "是否预设", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean isPreset;

	/**
	 * 属性状态
	 */
	@Schema(description = "属性状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "启用/禁用")
	private String status;

	/**
	 * 属性类型
	 */
	@Schema(description = "属性类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "事件/用户")
	private String type;

	/**
	 * 数据类型
	 */
	@Schema(description = "数据类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "string/int/datetime/json")
	private String dataType;

	/**
	 * 精度
	 */
	@Schema(description = "精度", requiredMode = Schema.RequiredMode.REQUIRED, example = "0/1/2/3")
	private int precisions;

	/**
	 * 分组
	 */
	@Schema(description = "分组", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String groupName;

	/**
	 * 排序
	 */
	@Schema(description = "排序", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1")
	private Integer orderNum;

	/**
	 * 单位
	 */
	@Schema(description = "单位", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private String unit;

	/**
	 * 标签
	 */
	@Schema(description = "标签", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "")
	private List<String> tag;

	/**
	 * 备注
	 */
	@Schema(description = "备注", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "test")
	private String remark;

	/**
	 * 更新人
	 */
	@Schema(description = "更新人", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "updater")
	private String updater;

	/**
	 * 更新时间
	 */
	@Schema(description = "更新时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 12:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Timestamp updateTime;

	/**
	 * 更新人
	 */
	@Schema(description = "更新人", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "updater")
	private String creator;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 12:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Timestamp createTime;

	/**
	 * 是否显示
	 */
	@Schema(description = "是否显示", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
    private Boolean display;

	/**
	 * 是否通用
	 */
	@Schema(description = "是否通用", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "true/false")
	private Boolean isCommon;

	public NormalProperty(TblNormalProperty tblNormalProperty) {
		this.setNormalPropertyId(tblNormalProperty.getNormalPropertyId());
		this.setName(tblNormalProperty.getName());
		this.setDisplayName(tblNormalProperty.getDisplayName());
		this.setDataType(tblNormalProperty.getDataType());
		this.setUnit(tblNormalProperty.getUnit());
		this.setGroupName(tblNormalProperty.getGroupName());
		this.setOrderNum(tblNormalProperty.getOrderNum());
		this.setPrecisions(tblNormalProperty.getPrecisions());
		this.setRemark(tblNormalProperty.getRemark());
		this.setCreateTime(tblNormalProperty.getCreateTime());
		this.setUpdateTime(tblNormalProperty.getUpdateTime());
		this.setStatus(tblNormalProperty.getStatus());
		this.setType(tblNormalProperty.getType());
		this.setProjectName(tblNormalProperty.getProjectName());
		this.setIsPreset(tblNormalProperty.getIsPreset());
		this.setTag(StringUtils.isEmpty(tblNormalProperty.getTag()) ? null
				: Arrays.asList(tblNormalProperty.getTag().split(",")));
		this.setCreator(tblNormalProperty.getCreator());
		this.setUpdater(tblNormalProperty.getUpdater());
		this.setDisplay(tblNormalProperty.getDisplay());
		this.setIsCommon(tblNormalProperty.getIsCommon());
	}

}
