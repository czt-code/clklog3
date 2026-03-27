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

package com.zcunsoft.clklog.processing.model;

import lombok.Data;

/**
 * 请求数据模型.
 */
@Data
public class RawMessage {

    /**
     * 批量上传时的日志数据数组.
     */
    private String data_list;

    /**
     * 项目编码.
     */
    private String project;

    /**
     * 凭据.
     */
    private String token;

    /**
     * 单条上传时的日志数据.
     */
    private String data;

    /**
     * 数据是否有gzip.
     */
    private String gzip = "0";

    /**
     * 校验.
     */
    private String crc;

    /**
     * 客户端IP.
     */
    private String clientIp;

    /**
     * 用户代理.
     */
    private String ua;

    /**
     * 额外信息.
     */
    private String ext;

    /**
     * 接收时间.
     */
    private String receiveTime;
}
