package org.minispring.beans;

import java.lang.reflect.Field;

/**
 * Bean包装器 - 包装Bean实例并提供属性访问
 */
public class BeanWrapper {

    private final Object wrappedObject;
    private final Class<?> wrappedClass;

    public BeanWrapper(Object wrappedObject) {
        this.wrappedObject = wrappedObject;
        this.wrappedClass = wrappedObject.getClass();
    }

    public Object getWrappedObject() {
        return wrappedObject;
    }

    public Class<?> getWrappedClass() {
        return wrappedClass;
    }

    /**
     * 设置属性值
     */
    public void setPropertyValue(String propertyName, Object value) throws BeansException {
        try {
            Field field = wrappedClass.getDeclaredField(propertyName);
            field.setAccessible(true);
            field.set(wrappedObject, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new BeansException("Failed to set property '" + propertyName + "'", e);
        }
    }

    /**
     * 获取属性值
     */
    public Object getPropertyValue(String propertyName) throws BeansException {
        try {
            Field field = wrappedClass.getDeclaredField(propertyName);
            field.setAccessible(true);
            return field.get(wrappedObject);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new BeansException("Failed to get property '" + propertyName + "'", e);
        }
    }
}
