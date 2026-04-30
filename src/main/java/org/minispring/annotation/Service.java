package org.minispring.annotation;

import java.lang.annotation.*;

/**
 * 服务层注解 - 标识一个类为服务层组件
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface Service {

    /**
     * Bean的名称
     */
    String value() default "";
}
