package org.minispring.annotation;

import java.lang.annotation.*;

/**
 * 切面注解 - 标识一个类为AOP切面
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Aspect {
}
