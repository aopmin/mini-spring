package org.minispring.aop;

/**
 * 切面增强器 - 包含切入点和拦截器
 */
public interface Advisor {

    /**
     * 获取切入点
     */
    Pointcut getPointcut();

    /**
     * 获取拦截器
     */
    MethodInterceptor getAdvice();
}
