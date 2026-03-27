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

package com.zcunsoft.clklog.api.models.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.sql.Timestamp;
import java.util.List;

/**
 * 用户基本信息.
 */
@Schema(description = "用户基本信息")
@Data
public class UserDetailInfo {

	@Schema(description = "用户ID")
	private String userId;

	@Schema(description = "匿名ID或登录ID")
	private String distinctIds;

	/**
	 * 国家
	 */
	@Schema(description = "国家或地区")
	private String country;

	/**
	 * 城市
	 */
	@Schema(description = "城市")
	private String city;

	/**
	 * 客户端IP
	 */
	@Schema(description = "客户端IP")
	private String clientIp;

	/**
	 * 渠道
	 */
	@Schema(description = "渠道")
	private String channel;

	/**
	 * 访客类型
	 */
	@Schema(description = "访客类型")
    private String visitorType;

	/**
	 * 设备制造商
	 */
	@Schema(description = "设备制造商")
	private String manufacturer;

	/**
	 * 浏览量
	 */
	@Schema(description = "浏览量(PV)")
	private Long pv;

	/**
	 * 访问次数
	 */
	@Schema(description = "访问次数")
	private Long visitCount;

	/**
	 * 访问时长
	 */
	@Schema(description = "访问时长")
	private Long visitTime;

	/**
	 * 平均访问时长
	 */
    @Schema(description = "平均访问时长")
    private float avgVisitTime;

	/**
	 * 平均访问页数
	 */
    @Schema(description = "平均访问页数")
    private float avgPv;

	/**
	 * 最近访问时间
	 */
    @Schema(description = "最近访问时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Timestamp latestTime;

	/**
	 * 首次访问时间
	 */
    @Schema(description = "首次访问时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Timestamp firstTime;

	/**
	 * 用户地域统计
	 */
    @Schema(description = "用户地域统计")
    private List<UserArea> areaList;
}
