package com.easy.run.aspect;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import com.easy.etl.core.init.Config;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.ext.plugin.debug.DebugWrite;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.TimeInterval;

@Aspect
public class ControllerAspect {
	private final String execution = "execution(* com.easy.system.*.controller.*.*(..))||execution(* com.easy.etl.*.controller.*.*(..))||execution(* com.easy.etl.*.*.controller.*.*(..))";

	@Value("${spring.resultLength:-1}")
	private int resultLength;

	@Before(execution)
	public void before(JoinPoint point) throws Throwable {
		ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		HttpServletRequest request = attributes.getRequest();

		Signature signature = point.getSignature();
		MethodSignature methodSignature = (MethodSignature) signature;
		if (Config.dev) {
			DebugWrite.beforeWrite(request, methodSignature);
		}
	}

	@Around(execution)
	public Object around(ProceedingJoinPoint point) throws Throwable {
		
		ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		HttpServletRequest request = attributes.getRequest();
		Signature signature = point.getSignature();
		MethodSignature methodSignature = (MethodSignature) signature;
		
		Object[] objects = point.getArgs();
		
		Object[] arguments = new Object[objects.length];
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] instanceof ServletRequest || objects[i] instanceof ServletResponse
					|| objects[i] instanceof MultipartFile) {
				
				continue;
			}
			arguments[i] = objects[i];
		}
		TimeInterval timer = DateUtil.timer();
		
		Object object = point.proceed();
		if (Config.dev) {
			DebugWrite.write(request, methodSignature, JsonKit.toJsonString(arguments), JsonKit.toJsonString(object),
					resultLength, timer.interval());
		}
		return object;
	}

}

