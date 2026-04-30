package org.minispring.context;

import org.minispring.beans.BeansException;
import org.minispring.beans.factory.AutowiredAnnotationBeanPostProcessor;
import org.minispring.beans.factory.BeanPostProcessor;
import org.minispring.beans.factory.DefaultListableBeanFactory;

/**
 * 抽象应用上下文 - 实现容器生命周期的模板模式
 */
public abstract class AbstractApplicationContext implements ApplicationContext {

    protected DefaultListableBeanFactory beanFactory;
    private ApplicationContext parent;

    public AbstractApplicationContext() {
        this.beanFactory = new DefaultListableBeanFactory();
    }

    public AbstractApplicationContext(ApplicationContext parent) {
        this();
        this.parent = parent;
    }

    @Override
    public void refresh() throws BeansException {
        // 1. 准备BeanFactory
        prepareBeanFactory();

        // 2. 注册Bean后处理器
        registerBeanPostProcessors();

        // 3. 初始化所有单例Bean
        finishBeanFactoryInitialization();
    }

    /**
     * 准备BeanFactory
     */
    protected void prepareBeanFactory() {
        // 注册内置的Bean后处理器
        beanFactory.addBeanPostProcessor(new AutowiredAnnotationBeanPostProcessor(beanFactory));
    }

    /**
     * 注册Bean后处理器
     */
    protected void registerBeanPostProcessors() {
        // 获取所有BeanPostProcessor类型的Bean并注册
        String[] processorNames = beanFactory.getBeanNamesForType(BeanPostProcessor.class);
        for (String processorName : processorNames) {
            BeanPostProcessor processor = beanFactory.getBean(processorName, BeanPostProcessor.class);
            beanFactory.addBeanPostProcessor(processor);
        }

        // 注册AOP Bean后处理器
        beanFactory.addBeanPostProcessor(new org.minispring.aop.AopBeanPostProcessor(this.beanFactory));
    }

    /**
     * 完成BeanFactory的初始化
     */
    protected void finishBeanFactoryInitialization() {
        // 预实例化所有单例Bean
        beanFactory.preInstantiateSingletons();
    }

    @Override
    public Object getBean(String name) throws BeansException {
        return beanFactory.getBean(name);
    }

    @Override
    public <T> T getBean(String name, Class<T> requiredType) throws BeansException {
        return beanFactory.getBean(name, requiredType);
    }

    @Override
    public boolean containsBean(String name) {
        return beanFactory.containsBean(name);
    }

    @Override
    public boolean isSingleton(String name) {
        return beanFactory.isSingleton(name);
    }

    @Override
    public boolean isPrototype(String name) {
        return beanFactory.isPrototype(name);
    }

    @Override
    public String[] getBeanNamesForType(Class<?> type) {
        return beanFactory.getBeanNamesForType(type);
    }

    @Override
    public <T> T[] getBeansOfType(Class<T> type) throws BeansException {
        return beanFactory.getBeansOfType(type);
    }

    @Override
    public String[] getBeanDefinitionNames() {
        return beanFactory.getBeanDefinitionNames();
    }

    @Override
    public ApplicationContext getParent() {
        return parent;
    }

    /**
     * 获取底层的BeanFactory
     */
    public DefaultListableBeanFactory getBeanFactory() {
        return beanFactory;
    }
}
