package org.minispring.aop;

import java.lang.reflect.Method;

/**
 * 切入点接口 - 定义匹配规则
 */
public interface Pointcut {

    /**
     * 检查方法是否匹配切入点
     * @param method 方法
     * @return true如果匹配
     */
    boolean matches(Method method);
}
