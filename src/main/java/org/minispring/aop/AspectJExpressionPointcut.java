package org.minispring.aop;

import java.lang.reflect.Method;
import java.util.regex.Pattern;

/**
 * AspectJ表达式切入点 - 简化版，支持方法名匹配
 */
public class AspectJExpressionPointcut implements Pointcut {

    private final String expression;
    private Pattern pattern;

    public AspectJExpressionPointcut(String expression) {
        this.expression = expression;
        this.pattern = compileExpression(expression);
    }

    @Override
    public boolean matches(Method method) {
        // 匹配方法名
        String methodName = method.getName();
        return pattern.matcher(methodName).matches();
    }

    /**
     * 编译表达式为正则表达式
     */
    private Pattern compileExpression(String expression) {
        // 简化实现：支持 * 通配符
        String regex = expression
            .replace(".", "\\.")
            .replace("*", ".*")
            .replace("..", ".*");
        return Pattern.compile(regex);
    }

    public String getExpression() {
        return expression;
    }
}
