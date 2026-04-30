package org.minispring.aop;

import java.lang.reflect.Method;

/**
 * 前置通知接口
 */
public interface MethodBeforeAdvice extends MethodInterceptor {

    /**
     * 在方法执行前调用
     */
    void before(Method method, Object[] args, Object target) throws Throwable;

    @Override
    default Object invoke(MethodInvocation invocation) throws Throwable {
        before(invocation.getMethod(), invocation.getArguments(), invocation.getThis());
        return invocation.proceed();
    }
}
