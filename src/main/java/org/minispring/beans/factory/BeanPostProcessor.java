package org.minispring.beans.factory;

/**
 * Bean后处理器接口 - 用于在Bean初始化前后进行处理
 */
public interface BeanPostProcessor {

    /**
     * 在Bean初始化之前调用
     * @param bean the new bean instance
     * @param beanName the name of the bean
     * @return the bean instance to use (possibly the same)
     */
    Object postProcessBeforeInitialization(Object bean, String beanName);

    /**
     * 在Bean初始化之后调用
     * @param bean the new bean instance
     * @param beanName the name of the bean
     * @return the bean instance to use (possibly the same)
     */
    Object postProcessAfterInitialization(Object bean, String beanName);
}
