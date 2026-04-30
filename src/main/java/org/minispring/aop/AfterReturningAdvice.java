package org.minispring.aop;

import java.lang.reflect.Method;

/**
 * 后置返回通知接口
 */
public interface AfterReturningAdvice extends MethodInterceptor {

    /**
     * 在方法执行后调用（正常返回时）
     */
    void afterReturning(Object returnValue, Method method, Object[] args, Object target) throws Throwable;

    @Override
    default Object invoke(MethodInvocation invocation) throws Throwable {
        Object returnValue = invocation.proceed();
        afterReturning(returnValue, invocation.getMethod(), invocation.getArguments(), invocation.getThis());
        return returnValue;
    }
}
