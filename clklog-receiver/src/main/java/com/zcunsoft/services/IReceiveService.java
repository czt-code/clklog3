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

package com.zcunsoft.services;

import com.zcunsoft.model.RawMessage;
import com.zcunsoft.model.Response;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 接收服务接口.
 */
public interface IReceiveService {
    /**
     * 解析日志.
     *
     * @param rawMessage 请求数据模型
     * @param request       客户端请求信息
     */
    Response extractLog(RawMessage rawMessage, HttpServletRequest request);

    /**
     * 保存数据到Kafka.
     *
     * @param rawMessageList 请求数据模型列表
     */
    void enqueueKafka(List<RawMessage> rawMessageList);

    /**
     * 加载项目配置信息.
     */
    void loadProjectSetting();

    void checkKafkaHealth();
}
