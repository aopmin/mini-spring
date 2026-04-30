package org.minispring.aop;

import org.minispring.beans.factory.BeanPostProcessor;
import org.minispring.beans.factory.DefaultListableBeanFactory;
import org.minispring.beans.factory.ListableBeanFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * AOP Bean后处理器 - 在Bean初始化后应用AOP代理
 */
public class AopBeanPostProcessor implements BeanPostProcessor {

    private final DefaultListableBeanFactory beanFactory;
    private final List<Advisor> advisors = new ArrayList<>();
    private boolean advisorsInitialized = false;

    public AopBeanPostProcessor(DefaultListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        // 延迟初始化Advisor列表，避免在创建Advisor Bean时触发无限循环
        if (!advisorsInitialized) {
            initializeAdvisors();
            advisorsInitialized = true;
        }

        // 检查是否需要代理
        List<MethodInterceptor> interceptors = new ArrayList<>();
        for (Advisor advisor : advisors) {
            // 检查所有方法是否匹配切入点
            for (java.lang.reflect.Method method : bean.getClass().getMethods()) {
                if (advisor.getPointcut().matches(method)) {
                    interceptors.add(advisor.getAdvice());
                    break;
                }
            }
        }

        if (interceptors.isEmpty()) {
            return bean;
        }

        // 创建代理
        AdvisedSupport advisedSupport = new AdvisedSupport();
        advisedSupport.setTarget(bean);
        advisedSupport.setTargetClass(bean.getClass());

        AopConfig aopConfig = new AopConfig();
        aopConfig.setPointcut(advisors.get(0).getPointcut());
        for (MethodInterceptor interceptor : interceptors) {
            aopConfig.addAdvice(interceptor);
        }
        advisedSupport.setAopConfig(aopConfig);

        ProxyFactory proxyFactory = new ProxyFactory(advisedSupport);
        return proxyFactory.getProxy();
    }

    /**
     * 初始化Advisor列表
     */
    private void initializeAdvisors() {
        // 获取所有Advisor类型的Bean名称
        String[] advisorNames = beanFactory.getBeanNamesForType(Advisor.class);
        for (String advisorName : advisorNames) {
            // 直接从单例缓存获取，避免触发bean创建流程
            Object advisorBean = beanFactory.getSingleton(advisorName);
            if (advisorBean != null && advisorBean instanceof Advisor) {
                advisors.add((Advisor) advisorBean);
            } else {
                // 如果不在缓存中，尝试直接创建（避免无限循环）
                try {
                    advisorBean = beanFactory.getBean(advisorName);
                    if (advisorBean instanceof Advisor) {
                        advisors.add((Advisor) advisorBean);
                    }
                } catch (Exception e) {
                    // 忽略无法创建的Advisor
                }
            }
        }
    }
}
