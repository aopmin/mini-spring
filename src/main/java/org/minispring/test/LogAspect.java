package org.minispring.test;

import org.minispring.annotation.Aspect;
import org.minispring.annotation.Component;
import org.minispring.aop.Advisor;
import org.minispring.aop.AspectJExpressionPointcut;
import org.minispring.aop.DefaultPointcutAdvisor;
import org.minispring.aop.MethodBeforeAdvice;

import java.lang.reflect.Method;

/**
 * 日志切面
 */
@Aspect
@Component("logAspect")
public class LogAspect implements Advisor {

    private final AspectJExpressionPointcut pointcut;
    private final MethodBeforeAdvice advice;

    public LogAspect() {
        // 匹配所有以"test"开头的方法
        this.pointcut = new AspectJExpressionPointcut("test*");
        this.advice = new MethodBeforeAdvice() {
            @Override
            public void before(Method method, Object[] args, Object target) throws Throwable {
                System.out.println("[AOP] 前置通知: 准备执行 " + method.getName());
            }
        };
    }

    @Override
    public AspectJExpressionPointcut getPointcut() {
        return pointcut;
    }

    @Override
    public MethodBeforeAdvice getAdvice() {
        return advice;
    }
}
