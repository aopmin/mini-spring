package org.minispring.beans.factory;

import org.minispring.beans.BeansException;

/**
 * Bean工厂接口 - 核心IoC容器接口
 */
public interface BeanFactory {

    /**
     * 根据名称获取Bean
     * @param name Bean名称
     * @return Bean实例
     * @throws BeansException 如果Bean不存在或创建失败
     */
    Object getBean(String name) throws BeansException;

    /**
     * 根据名称和类型获取Bean
     * @param name Bean名称
     * @param requiredType Bean类型
     * @return Bean实例
     * @throws BeansException 如果Bean不存在或类型不匹配
     */
    <T> T getBean(String name, Class<T> requiredType) throws BeansException;

    /**
     * 检查Bean是否存在
     * @param name Bean名称
     * @return true如果Bean存在
     */
    boolean containsBean(String name);

    /**
     * 检查是否为单例Bean
     * @param name Bean名称
     * @return true如果为单例
     */
    boolean isSingleton(String name);

    /**
     * 检查是否为原型Bean
     * @param name Bean名称
     * @return true如果为原型
     */
    boolean isPrototype(String name);
}
