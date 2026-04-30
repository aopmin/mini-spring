package org.minispring.aop;

import java.lang.reflect.Method;
import java.util.List;

/**
 * 反射方法调用实现
 */
public class ReflectiveMethodInvocation implements MethodInvocation {

    protected final Object target;
    protected final Method method;
    protected final Object[] arguments;
    protected final List<MethodInterceptor> interceptors;
    private int currentInterceptorIndex = -1;

    public ReflectiveMethodInvocation(Object target, Method method, Object[] arguments, List<MethodInterceptor> interceptors) {
        this.target = target;
        this.method = method;
        this.arguments = arguments;
        this.interceptors = interceptors;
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
        // 如果所有拦截器都执行完毕，调用目标方法
        if (currentInterceptorIndex == interceptors.size() - 1) {
            return method.invoke(target, arguments);
        }

        // 获取下一个拦截器
        MethodInterceptor interceptor = interceptors.get(++currentInterceptorIndex);
        return interceptor.invoke(this);
    }
}
