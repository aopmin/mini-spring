package org.minispring.aop;

import java.util.ArrayList;
import java.util.List;

/**
 * AOP配置 - 包含切入点和通知
 */
public class AopConfig {

    private Pointcut pointcut;
    private List<MethodInterceptor> advices = new ArrayList<>();

    public Pointcut getPointcut() {
        return pointcut;
    }

    public void setPointcut(Pointcut pointcut) {
        this.pointcut = pointcut;
    }

    public List<MethodInterceptor> getAdvices() {
        return advices;
    }

    public void addAdvice(MethodInterceptor advice) {
        this.advices.add(advice);
    }
}
