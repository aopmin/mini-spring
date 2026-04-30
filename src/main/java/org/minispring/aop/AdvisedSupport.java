package org.minispring.aop;

import java.util.ArrayList;
import java.util.List;

/**
 * 增强支持 - 组合AOP配置和目标对象
 */
public class AdvisedSupport {

    private AopConfig aopConfig;
    private Object target;
    private Class<?> targetClass;
    private List<MethodInterceptor> interceptors = new ArrayList<>();

    public AdvisedSupport() {
    }

    public AopConfig getAopConfig() {
        return aopConfig;
    }

    public void setAopConfig(AopConfig aopConfig) {
        this.aopConfig = aopConfig;
        if (aopConfig != null) {
            this.interceptors.addAll(aopConfig.getAdvices());
        }
    }

    public Object getTarget() {
        return target;
    }

    public void setTarget(Object target) {
        this.target = target;
        this.targetClass = target.getClass();
    }

    public Class<?> getTargetClass() {
        return targetClass;
    }

    public void setTargetClass(Class<?> targetClass) {
        this.targetClass = targetClass;
    }

    public List<MethodInterceptor> getInterceptors() {
        return interceptors;
    }

    public boolean pointcutMatch(MethodInvocation invocation) {
        if (aopConfig == null || aopConfig.getPointcut() == null) {
            return false;
        }
        return aopConfig.getPointcut().matches(invocation.getMethod());
    }
}
