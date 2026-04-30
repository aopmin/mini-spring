package org.minispring.test;

import org.minispring.annotation.Autowired;
import org.minispring.annotation.Service;

/**
 * 用户服务层
 */
@Service
public class UserService implements UserServiceInterface {

    @Autowired
    private UserRepository userRepository;

    public void register(String username) {
        System.out.println("UserService: 开始注册用户 " + username);
        userRepository.saveUser(username);
        System.out.println("UserService: 用户注册完成");
    }

    public String getUser(String username) {
        System.out.println("UserService: 查询用户 " + username);
        return userRepository.findUser(username);
    }

    // 用于测试AOP的方法
    public void testMethod() {
        System.out.println("执行testMethod方法");
    }
}
