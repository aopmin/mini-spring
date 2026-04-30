package org.minispring.annotation;

import java.lang.annotation.*;

/**
 * 自动装配注解 - 标识需要自动注入的字段或方法
 */
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.CONSTRUCTOR})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Autowired {

    /**
     * 是否必须注入
     */
    boolean required() default true;
}
