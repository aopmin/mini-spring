package org.minispring.test;

import org.minispring.context.AnnotationConfigApplicationContext;

/**
 * 主程序 - 测试简易版Spring框架
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== 简易版Spring框架测试 ===\n");

        // 1. 创建应用上下文，扫描指定包
        System.out.println("1. 创建应用上下文，扫描包: org.minispring.test");
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext("org.minispring.test");

        // 2. 测试IoC容器功能
        System.out.println("\n2. 测试IoC容器功能:");
        testIoC(context);

        // 3. 测试AOP功能
        System.out.println("\n3. 测试AOP功能:");
        testAOP(context);

        System.out.println("\n=== 测试完成 ===");
    }

    private static void testIoC(AnnotationConfigApplicationContext context) {
        // 获取UserService Bean
        UserServiceInterface userService = context.getBean("userService", UserServiceInterface.class);
        System.out.println("   - 获取userService Bean: " + userService);

        // 获取UserRepository Bean
        UserRepository userRepository = context.getBean("userRepository", UserRepository.class);
        System.out.println("   - 获取userRepository Bean: " + userRepository);

        // 测试依赖注入
        System.out.println("   - 测试依赖注入:");
        userService.register("张三");

        // 测试查询
        System.out.println("   - 测试查询:");
        String user = userService.getUser("李四");
        System.out.println("   - 查询结果: " + user);
    }

    private static void testAOP(AnnotationConfigApplicationContext context) {
        // 获取UserService Bean（应该已经被代理）
        UserServiceInterface userService = context.getBean("userService", UserServiceInterface.class);
        System.out.println("   - 获取userService Bean（已代理）: " + userService.getClass().getName());

        // 测试AOP拦截
        System.out.println("   - 测试AOP拦截（调用testMethod）:");
        userService.testMethod();
    }
}
