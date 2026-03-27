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

package com.zcunsoft.clklog.api.models.visituri;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.NotEmpty;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zcunsoft.clklog.api.handlers.IChannel;
import com.zcunsoft.clklog.api.handlers.IVisitorType;
import com.zcunsoft.clklog.api.models.BaseSort;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "分页获取来源网站详情的请求")
@Data
@EqualsAndHashCode(callSuper = true)
public class GetVisitUriDetailPageRequest extends BaseSort {

	/**
	 * 页码
	 */
	@Schema(description = "页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	private int pageNum;

	/**
	 * 页长
	 */
	@Schema(description = "页长", requiredMode = Schema.RequiredMode.REQUIRED, example = "50")
	private int pageSize;

	/**
	 * 渠道
	 */
	@Schema(description = "渠道", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"安卓\",\"苹果\",\"网站\",\"微信小程序\"]")
	@IChannel
	private List<String> channel = new ArrayList<>();

	/**
	 * 国家或地区
	 */
	@Schema(description = "国家或地区", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"美国\",\"全球\"]")
	private List<String> country;

	/**
	 * 省份
	 */
	@Schema(description = "省份", requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"上海\",\"北京\",\"其他\"]")
	private List<String> province;

	/**
	 * 访客类型
	 */
	@Schema(description = "访客类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "新访客/老访客/全部")
	@IVisitorType
	private String visitorType;
	/**
	 * 开始时间
	 */
	@Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2023-06-08")
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	private Timestamp startTime;

	/**
	 * 结束时间
	 */
	@Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "2023-06-10")
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	private Timestamp endTime;

	/**
	 * 项目编码
	 */
	@Schema(description = "项目编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
	@NotEmpty(message = "项目编码不能为空")
	private String projectName;

	@Schema(description = "路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
	private String uriPath;

	@Schema(description = "是否模糊搜索路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "true:模糊搜索、false:精准搜索")
	private boolean needFuzzySearchUriPath;

	@Schema(description = "查询选项", requiredMode = Schema.RequiredMode.REQUIRED, example = "All/Entry/Exit")
	private String selectOption;

	@Schema(description = "查询参数", requiredMode = Schema.RequiredMode.REQUIRED, example = "")
	private String searchParam;
}
