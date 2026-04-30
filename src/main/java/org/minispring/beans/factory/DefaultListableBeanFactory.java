package org.minispring.beans.factory;

import org.minispring.beans.BeanDefinition;
import org.minispring.beans.BeansException;
import org.minispring.beans.PropertyValue;
import org.minispring.beans.BeanWrapper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 默认可列举Bean工厂 - 核心IoC容器实现
 */
public class DefaultListableBeanFactory implements ListableBeanFactory {

    // Bean定义映射
    private final Map<String, BeanDefinition> beanDefinitionMap = new ConcurrentHashMap<>();

    // 单例Bean缓存
    private final Map<String, Object> singletonObjects = new ConcurrentHashMap<>();

    // Bean后处理器列表
    private final List<BeanPostProcessor> beanPostProcessors = new ArrayList<>();

    /**
     * 注册Bean定义
     */
    public void registerBeanDefinition(String beanName, BeanDefinition beanDefinition) {
        beanDefinitionMap.put(beanName, beanDefinition);
    }

    /**
     * 预实例化单例Bean
     */
    public void preInstantiateSingletons() throws BeansException {
        for (String beanName : beanDefinitionMap.keySet()) {
            BeanDefinition beanDefinition = beanDefinitionMap.get(beanName);
            if (beanDefinition.isSingleton() && !beanDefinition.isLazyInit()) {
                getBean(beanName);
            }
        }
    }

    @Override
    public Object getBean(String name) throws BeansException {
        // 1. 检查单例缓存
        Object singletonObject = singletonObjects.get(name);
        if (singletonObject != null) {
            return singletonObject;
        }

        // 2. 获取Bean定义
        BeanDefinition beanDefinition = beanDefinitionMap.get(name);
        if (beanDefinition == null) {
            throw new BeansException("No bean named '" + name + "' defined");
        }

        // 3. 创建Bean实例（单例Bean会在createBean中放入缓存）
        Object bean = createBean(name, beanDefinition);

        return bean;
    }

    @Override
    public <T> T getBean(String name, Class<T> requiredType) throws BeansException {
        Object bean = getBean(name);
        if (!requiredType.isInstance(bean)) {
            throw new BeansException("Bean '" + name + "' is not of type " + requiredType.getName());
        }
        return requiredType.cast(bean);
    }

    @Override
    public boolean containsBean(String name) {
        return beanDefinitionMap.containsKey(name) || singletonObjects.containsKey(name);
    }

    @Override
    public boolean isSingleton(String name) {
        BeanDefinition beanDefinition = beanDefinitionMap.get(name);
        return beanDefinition != null && beanDefinition.isSingleton();
    }

    /**
     * 获取单例对象（不触发创建）
     */
    public Object getSingleton(String name) {
        return singletonObjects.get(name);
    }

    @Override
    public boolean isPrototype(String name) {
        BeanDefinition beanDefinition = beanDefinitionMap.get(name);
        return beanDefinition != null && beanDefinition.isPrototype();
    }

    @Override
    public String[] getBeanNamesForType(Class<?> type) {
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, BeanDefinition> entry : beanDefinitionMap.entrySet()) {
            try {
                Class<?> beanClass = Class.forName(entry.getValue().getClassName());
                if (type.isAssignableFrom(beanClass)) {
                    result.add(entry.getKey());
                }
            } catch (ClassNotFoundException e) {
                // 忽略无法加载的类
            }
        }
        return result.toArray(new String[0]);
    }

    @Override
    public <T> T[] getBeansOfType(Class<T> type) throws BeansException {
        List<T> result = new ArrayList<>();
        for (String beanName : getBeanNamesForType(type)) {
            result.add(type.cast(getBean(beanName)));
        }
        return result.toArray((T[]) java.lang.reflect.Array.newInstance(type, result.size()));
    }

    @Override
    public String[] getBeanDefinitionNames() {
        return beanDefinitionMap.keySet().toArray(new String[0]);
    }

    /**
     * 添加Bean后处理器
     */
    public void addBeanPostProcessor(BeanPostProcessor beanPostProcessor) {
        beanPostProcessors.add(beanPostProcessor);
    }

    /**
     * 创建Bean实例
     */
    protected Object createBean(String beanName, BeanDefinition beanDefinition) throws BeansException {
        try {
            // 1. 实例化Bean
            Object bean = instantiateBean(beanDefinition);

            // 2. 属性填充
            populateBean(beanName, bean, beanDefinition);

            // 3. 如果是单例Bean，先放入缓存（避免循环依赖问题）
            if (beanDefinition.isSingleton()) {
                singletonObjects.put(beanName, bean);
            }

            // 4. 初始化Bean
            bean = initializeBean(beanName, bean, beanDefinition);

            // 5. 如果是单例Bean，更新缓存（Bean后处理器可能返回代理对象）
            if (beanDefinition.isSingleton()) {
                singletonObjects.put(beanName, bean);
            }

            return bean;
        } catch (Exception e) {
            // 如果创建失败，从缓存中移除
            singletonObjects.remove(beanName);
            throw new BeansException("Failed to create bean '" + beanName + "'", e);
        }
    }

    /**
     * 实例化Bean
     */
    protected Object instantiateBean(BeanDefinition beanDefinition) throws Exception {
        Class<?> beanClass = Class.forName(beanDefinition.getClassName());
        Constructor<?> constructor = beanClass.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    /**
     * 属性填充
     */
    protected void populateBean(String beanName, Object bean, BeanDefinition beanDefinition) throws BeansException {
        for (PropertyValue propertyValue : beanDefinition.getPropertyValues()) {
            String propertyName = propertyValue.getName();
            Object propertyValueObj = propertyValue.getValue();

            // 如果属性值是Bean引用，先获取Bean
            if (propertyValueObj instanceof String) {
                String refName = (String) propertyValueObj;
                if (refName.startsWith("${") && refName.endsWith("}")) {
                    // 处理占位符
                    continue;
                }
                // 尝试作为Bean引用
                if (containsBean(refName)) {
                    propertyValueObj = getBean(refName);
                }
            }

            try {
                BeanWrapper beanWrapper = new BeanWrapper(bean);
                beanWrapper.setPropertyValue(propertyName, propertyValueObj);
            } catch (BeansException e) {
                throw new BeansException("Failed to set property '" + propertyName + "' on bean '" + beanName + "'", e);
            }
        }
    }

    /**
     * 初始化Bean
     */
    protected Object initializeBean(String beanName, Object bean, BeanDefinition beanDefinition) throws BeansException {
        // 1. 调用Bean后处理器的postProcessBeforeInitialization
        Object wrappedBean = bean;
        for (BeanPostProcessor processor : beanPostProcessors) {
            wrappedBean = processor.postProcessBeforeInitialization(wrappedBean, beanName);
        }

        // 2. 调用初始化方法
        try {
            if (beanDefinition.getInitMethodName() != null) {
                Method initMethod = bean.getClass().getMethod(beanDefinition.getInitMethodName());
                initMethod.invoke(wrappedBean);
            }
        } catch (Exception e) {
            throw new BeansException("Failed to invoke init method on bean '" + beanName + "'", e);
        }

        // 3. 调用Bean后处理器的postProcessAfterInitialization
        for (BeanPostProcessor processor : beanPostProcessors) {
            wrappedBean = processor.postProcessAfterInitialization(wrappedBean, beanName);
        }

        return wrappedBean;
    }
}
