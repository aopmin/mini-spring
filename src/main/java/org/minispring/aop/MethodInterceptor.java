package org.minispring.aop;

/**
 * 方法拦截器接口 - AOP核心接口
 */
public interface MethodInterceptor {

    /**
     * 拦截方法调用
     * @param invocation 方法调用信息
     * @return 方法返回值
     * @throws Throwable 异常
     */
    Object invoke(MethodInvocation invocation) throws Throwable;
}
