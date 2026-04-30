package org.minispring.annotation;

import java.lang.annotation.*;

/**
 * 数据访问层注解 - 标识一个类为数据访问层组件
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface Repository {

    /**
     * Bean的名称
     */
    String value() default "";
}
