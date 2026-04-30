package org.minispring.aop;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * JDK动态代理实现
 */
public class JdkDynamicAopProxy implements InvocationHandler {

    private final AdvisedSupport advised;

    public JdkDynamicAopProxy(AdvisedSupport advised) {
        this.advised = advised;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 获取目标对象
        Object target = advised.getTarget();

        // 检查是否匹配切入点
        if (advised.pointcutMatch(new SimpleMethodInvocation(target, method, args))) {
            // 创建方法调用
            List<MethodInterceptor> interceptors = advised.getInterceptors();
            MethodInvocation invocation = new ReflectiveMethodInvocation(target, method, args, interceptors);
            return invocation.proceed();
        }

        // 不匹配切入点，直接调用目标方法
        return method.invoke(target, args);
    }

    /**
     * 获取代理对象
     */
    public Object getProxy() {
        return Proxy.newProxyInstance(
            getClass().getClassLoader(),
            advised.getTargetClass().getInterfaces(),
            this
        );
    }

    /**
     * 简单的方法调用实现（用于切入点匹配）
     */
    private static class SimpleMethodInvocation implements MethodInvocation {
        private final Object target;
        private final Method method;
        private final Object[] arguments;

        public SimpleMethodInvocation(Object target, Method method, Object[] arguments) {
            this.target = target;
            this.method = method;
            this.arguments = arguments;
        }

        @Override
        public Method getMethod() {
            return method;
        }

        @Override
        public Object[] getArguments() {
            return arguments;
        }

        @Override
        public Object getThis() {
            return target;
        }

        @Override
        public Object proceed() throws Throwable {
            return method.invoke(target, arguments);
        }
    }
}
