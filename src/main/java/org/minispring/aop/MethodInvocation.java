package org.minispring.aop;

import java.lang.reflect.Method;

/**
 * 方法调用接口 - 封装方法调用信息
 */
public interface MethodInvocation {

    /**
     * 获取目标方法
     */
    Method getMethod();

    /**
     * 获取方法参数
     */
    Object[] getArguments();

    /**
     * 获取目标对象
     */
    Object getThis();

    /**
     * 继续执行拦截器链
     */
    Object proceed() throws Throwable;
}
