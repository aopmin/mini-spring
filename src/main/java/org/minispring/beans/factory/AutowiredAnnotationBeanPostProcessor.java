package org.minispring.beans.factory;

import org.minispring.annotation.Autowired;
import org.minispring.beans.BeansException;
import org.minispring.beans.BeanWrapper;

import java.lang.reflect.Field;

/**
 * 自动装配注解Bean后处理器 - 处理@Autowired注解
 */
public class AutowiredAnnotationBeanPostProcessor implements BeanPostProcessor {

    private final ListableBeanFactory beanFactory;

    public AutowiredAnnotationBeanPostProcessor(ListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        // 处理字段上的@Autowired注解
        Class<?> clazz = bean.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            if (field.isAnnotationPresent(Autowired.class)) {
                // 获取字段类型
                Class<?> fieldType = field.getType();
                // 查找匹配的Bean
                String[] beanNames = beanFactory.getBeanNamesForType(fieldType);

                if (beanNames.length == 0) {
                    Autowired autowired = field.getAnnotation(Autowired.class);
                    if (autowired.required()) {
                        throw new BeansException("No bean of type " + fieldType.getName() + " found for autowiring field " + field.getName());
                    }
                    continue;
                }

                // 获取Bean实例
                Object dependency = beanFactory.getBean(beanNames[0]);

                // 注入依赖
                try {
                    field.setAccessible(true);
                    field.set(bean, dependency);
                    System.out.println("  注入依赖: " + beanName + "." + field.getName() + " = " + beanNames[0]);
                } catch (IllegalAccessException e) {
                    throw new BeansException("Failed to inject dependency for field " + field.getName(), e);
                }
            }
        }

        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        return bean;
    }
}
