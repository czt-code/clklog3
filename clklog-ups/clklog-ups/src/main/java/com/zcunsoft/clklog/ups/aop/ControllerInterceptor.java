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

package com.zcunsoft.clklog.ups.aop;

import com.zcunsoft.clklog.common.utils.ObjectMapperUtil;
import com.zcunsoft.clklog.ups.models.enums.ErrorCode;
import com.zcunsoft.clklog.ups.models.response.ResponseBase;
import com.zcunsoft.clklog.ups.services.IAuthService;
import com.zcunsoft.clklog.ups.services.IOperRecordService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

@Aspect
@Component
public class ControllerInterceptor {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    IOperRecordService operRecordService;

    @Resource
    IAuthService authService;

    @Resource
    private ObjectMapperUtil objectMapper;

    private final static String el = "execution(* com.zcunsoft.clklog.ups.controllers..*(..)) and @annotation(org.springframework.web.bind.annotation.RequestMapping)";

    /**
     * 定义拦截规则：拦截com.zcunsoft.clklog.sysmgmt.controllers包下面的所有类中，有@RequestMapping注解的方法。
     */
    @Pointcut(el)
    public void controllerMethodPointcut() {
    }

    /**
     * 拦截器具体实现
     *
     * @param pjp
     * @return JsonResult（被拦截方法的执行结果，或需要登录的错误提示。）
     * @throws Throwable 
     */
    @Around("controllerMethodPointcut()") // 指定拦截器规则；也可以直接把“execution(*
    // com.xjj.........)”写进这里
    public Object Interceptor(ProceedingJoinPoint pjp) throws Throwable {

        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod(); // 获取被拦截的方法
        String methodName = method.getName(); // 获取被拦截的方法名
        String controllerName = signature.getDeclaringType().getSimpleName().replaceAll("Controller", "");

        boolean authed = false;

        if (controllerName.equalsIgnoreCase("auth") && methodName.equalsIgnoreCase("login")) {
            authed = true;

        } else {

            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                    .getRequest();
            String token = "";

            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    String name = cookie.getName();
                    if (name.equalsIgnoreCase("Admin-Token")) {
                        token = cookie.getValue();
                    }
                }
            }
            authed = true;
            if (!token.isEmpty()) {
                authed = authService.check(token, request.getRequestURI(), controllerName + "/" + methodName);
            }
        }

        String para = "";
        Object result = null;

        Object[] args = pjp.getArgs();
        for (Object arg : args) {
            if(arg instanceof ServletResponse||arg instanceof ServletRequest){
                continue;
            }
            try {
                para = objectMapper.writeValueAsString(arg);
            } catch (Exception e) {
                logger.error("", e);
            }
        }
        String resultContent = "";
        try {
            if (result == null) {
                if (authed) {
                    // 一切正常的情况下，继续执行被拦截的方法
                    result = pjp.proceed();
                } else {
                    result = new ResponseBase<Boolean>(ErrorCode.Forbidden, "禁止访问", false);
                }

                resultContent = objectMapper.writeValueAsString(result);
            }
        } catch (Throwable e) {
            logger.error("", e);
            throw e;
        }

        long endTime = System.currentTimeMillis();

        operRecordService.asyncAdd(endTime, methodName, controllerName, para, resultContent);

        return result;
    }
}