package org.minispring.annotation;

import java.lang.annotation.*;

/**
 * 组件注解 - 标识一个类为Spring组件
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Component {

    /**
     * Bean的名称
     */
    String value() default "";
}
