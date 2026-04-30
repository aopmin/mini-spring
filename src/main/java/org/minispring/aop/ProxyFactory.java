package org.minispring.aop;

/**
 * 代理工厂 - 创建AOP代理对象
 */
public class ProxyFactory {

    private final AdvisedSupport advisedSupport;

    public ProxyFactory(AdvisedSupport advisedSupport) {
        this.advisedSupport = advisedSupport;
    }

    /**
     * 获取代理对象
     */
    public Object getProxy() {
        // 如果目标类实现了接口，使用JDK动态代理
        if (advisedSupport.getTargetClass().getInterfaces().length > 0) {
            return new JdkDynamicAopProxy(advisedSupport).getProxy();
        }
        // 否则使用CGLIB代理（简化实现，这里只支持JDK动态代理）
        throw new UnsupportedOperationException("Only JDK dynamic proxy is supported");
    }
}
