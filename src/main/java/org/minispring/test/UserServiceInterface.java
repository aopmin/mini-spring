package org.minispring.test;

/**
 * 用户服务接口
 */
public interface UserServiceInterface {

    void register(String username);

    String getUser(String username);

    void testMethod();
}
