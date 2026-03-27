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

package com.zcunsoft.clklog.security.handle;

import com.zcunsoft.clklog.common.model.ResponseBase;
import com.zcunsoft.clklog.common.model.enums.ErrorCode;
import com.zcunsoft.clklog.common.utils.ObjectMapperUtil;
import com.zcunsoft.clklog.common.utils.ServletUtils;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;

/**
 * 认证失败处理类 返回未授权
 */
@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable {
    private static final long serialVersionUID = -8970718410437077606L;

    @Resource
    private ObjectMapperUtil objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException {
        if ("/inner-auth".equals(request.getRequestURI())) {
            //inner-auth路由为nginx auth_request模块鉴权，需要返回状态码401或403
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
        } else {
            String msg = String.format("请求访问：%s，认证失败，无法访问系统资源", request.getRequestURI());
            ResponseBase<String> resp = new ResponseBase<String>(ErrorCode.Forbidden.getValue(), msg, "");
            String strResp = objectMapper.writeValueAsString(resp);
            ServletUtils.renderString(response, strResp);
        }
    }
}
