package org.minispring.aop;

/**
 * 默认切入点增强器
 */
public class DefaultPointcutAdvisor implements Advisor {

    private Pointcut pointcut;
    private MethodInterceptor advice;

    public DefaultPointcutAdvisor() {
    }

    public DefaultPointcutAdvisor(Pointcut pointcut, MethodInterceptor advice) {
        this.pointcut = pointcut;
        this.advice = advice;
    }

    @Override
    public Pointcut getPointcut() {
        return pointcut;
    }

    public void setPointcut(Pointcut pointcut) {
        this.pointcut = pointcut;
    }

    @Override
    public MethodInterceptor getAdvice() {
        return advice;
    }

    public void setAdvice(MethodInterceptor advice) {
        this.advice = advice;
    }
}
