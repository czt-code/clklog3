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

package com.zcunsoft.clklog.sysmgmt.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;

/**
 * 首页
 */
@Controller
public class HomeController{

    /**
     * 访问首页
     *
     * @param request http请求
     * @return {@link String }
     */
    @RequestMapping("/")
    public String index(HttpServletRequest request)
    {
        String domain = request.getServerName();
        if(domain.contains("localhost")){
            return "redirect:"+"/doc.html";
        }else{
            return "redirect:"+"/authmanage/doc.html";
        }
    }
}
