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

package com.zcunsoft.clklog.api.aop;

import com.zcunsoft.clklog.security.annotation.RequiresLogin;
import com.zcunsoft.clklog.security.service.PermissionService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

/**
 * 拦截器
 */
@Aspect
@Component
public class ControllerInterceptor {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Resource
	PermissionService permissionService;

	private final static String el = "execution(* com.zcunsoft.clklog.api.controllers..*(..)) and @annotation(org.springframework.web.bind.annotation.RequestMapping)";

	@Pointcut(el)
	public void controllerMethodPointcut() {
	}

	/**
	 * 拦截器具体实现
	 *
	 * @param pjp ProceedingJoinPoint
	 * @return JsonResult（被拦截方法的执行结果，或需要登录的错误提示。）
	 */
	@Around("controllerMethodPointcut()") // 指定拦截器规则
	public Object Interceptor(ProceedingJoinPoint pjp) {
		MethodSignature signature = (MethodSignature) pjp.getSignature();
		Method method = signature.getMethod(); // 获取被拦截的方法
		String methodName = method.getName(); // 获取被拦截的方法名
		String controllerName = signature.getDeclaringType().getSimpleName().replaceAll("Controller", "");

		RequiresLogin requiresLogin = method.getAnnotation(RequiresLogin.class);
		boolean authed = permissionService.checkPermission(pjp.getArgs(), controllerName, methodName,
				Objects.nonNull(requiresLogin) ? false : true);

		Object result = null;
		try {
			if (authed) {
				result = pjp.proceed();
			} else {
				Class<?> clazz = Class.forName(signature.getReturnType().getName());
				result = clazz.newInstance();
				for (int i = 0; i < 2; i++) {
					clazz = clazz.getSuperclass();
					if (clazz.getName().equalsIgnoreCase("com.zcunsoft.clklog.common.model.ResponseBaseSlim")) {
						Field codeField = clazz.getDeclaredField("code");
						codeField.setAccessible(true);
						codeField.set(result, 403);
						Field msgField = clazz.getDeclaredField("msg");
						msgField.setAccessible(true);
						msgField.set(result, "资源不可用");
						break;
					}
				}
			}
		} catch (Throwable e) {
			logger.error("check permission error", e);
		}
		return result;
	}
}
