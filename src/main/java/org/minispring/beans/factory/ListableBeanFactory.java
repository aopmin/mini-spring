package org.minispring.beans.factory;

import org.minispring.beans.BeansException;

/**
 * 可列举Bean工厂接口
 * 扩展BeanFactory，支持枚举所有Bean
 */
public interface ListableBeanFactory extends BeanFactory {

    /**
     * 获取指定类型的Bean名称数组
     * @param type Bean类型
     * @return Bean名称数组
     */
    String[] getBeanNamesForType(Class<?> type);

    /**
     * 获取指定类型的Bean实例数组
     * @param type Bean类型
     * @return Bean实例数组
     */
    <T> T[] getBeansOfType(Class<T> type) throws BeansException;

    /**
     * 获取所有Bean的名称
     * @return Bean名称数组
     */
    String[] getBeanDefinitionNames();
}
