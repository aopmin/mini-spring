package org.minispring.aop;

/**
 * 环绕通知接口
 */
public interface AroundAdvice extends MethodInterceptor {

    /**
     * 环绕通知方法
     */
    Object around(MethodInvocation invocation) throws Throwable;

    @Override
    default Object invoke(MethodInvocation invocation) throws Throwable {
        return around(invocation);
    }
}
