package org.minispring.context;

import org.minispring.beans.factory.ListableBeanFactory;

/**
 * 应用上下文接口 - 扩展BeanFactory，提供更高级的功能
 */
public interface ApplicationContext extends ListableBeanFactory {

    /**
     * 刷新容器 - 初始化整个容器
     */
    void refresh();

    /**
     * 获取父上下文（如果有）
     */
    ApplicationContext getParent();
}
