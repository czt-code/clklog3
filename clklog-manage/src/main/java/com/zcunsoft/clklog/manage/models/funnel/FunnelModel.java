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

package com.zcunsoft.clklog.manage.models.funnel;

import java.sql.Timestamp;
import java.util.Objects;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zcunsoft.clklog.manage.entity.mysql.TblFunnel;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 漏斗模型
 */
@Data
public class FunnelModel {

	private String funnelId;

	/**
	 * 项目编码
	 */
	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "clklog")
	@NotNull(message = "项目编码不能为空")
	private String projectName;

	/**
	 * 漏斗名称
	 */
	@Schema(description = "漏斗名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "test")
	@NotNull(message = "漏斗名称不能为空")
	private String name;

	/**
	 * 时间区间
	 */
	@Schema(description = "窗口期", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "当日")
	private String funnelWindow;

	/**
	 * 查询参数
	 */
	@Schema(description = "查询参数", requiredMode = Schema.RequiredMode.REQUIRED)
	@NotEmpty(message = "查询参数不能为空")
	private String queryParams;

	/**
	 * 备注
	 */

	@Schema(description = "备注", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
	private String remark;

	/**
	 * 创建人
	 */
	@Schema(description = "创建者", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "admin")
	private String creator;

	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 12:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Timestamp createTime;

	@Schema(description = "更新时间", requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "2024-03-15 12:00:00")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Timestamp updateTime;

	@Schema(description = "是否所有者")
	private boolean isOwner = false;

	public static FunnelModel mapFrom(TblFunnel tblFunnel, String currentUser) {
		FunnelModel ret = new FunnelModel();
		ret.setFunnelId(tblFunnel.getFunnelId());
		ret.setCreateTime(tblFunnel.getCreateTime());
		ret.setCreator(tblFunnel.getCreator());
		ret.setName(tblFunnel.getName());
		ret.setProjectName(tblFunnel.getProjectName());
		ret.setQueryParams(tblFunnel.getQueryParams());
		ret.setRemark(tblFunnel.getRemark());
		ret.setFunnelWindow(tblFunnel.getFunnelWindow());
		ret.setUpdateTime(tblFunnel.getUpdateTime());
		ret.setOwner(Objects.nonNull(tblFunnel.getCreator()) && tblFunnel.getCreator().equals(currentUser));
		return ret;
	}

	public TblFunnel asDomainModel() {
		TblFunnel ret = new TblFunnel();
		ret.setCreator(this.creator);
		ret.setName(this.name);
		ret.setProjectName(this.projectName);
		ret.setQueryParams(this.queryParams);
		ret.setRemark(this.remark);
		ret.setFunnelWindow(this.funnelWindow);
		ret.setUpdateTime(ret.getCreateTime());
		return ret;
	}

}
