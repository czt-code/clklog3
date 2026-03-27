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

package com.zcunsoft.controller;


import com.zcunsoft.model.RawMessage;
import com.zcunsoft.model.Response;
import com.zcunsoft.services.IReceiveService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;


/**
 * 日志接收控制器.
 */
@RestController
public class KafkaController {

    /**
     * 接收服务.
     */
    @Resource
    private IReceiveService receiveService;

    /**
     * 接收日志
     *
     * @param rawMessage 请求数据模型
     * @param request       客户端请求信息
     * @return 接收结果
     */
    @RequestMapping(value = "api/gp", method = {RequestMethod.GET, RequestMethod.POST})
    public ResponseEntity<Response> gp(RawMessage rawMessage, HttpServletRequest request) {
        Response response = receiveService.extractLog(rawMessage, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
