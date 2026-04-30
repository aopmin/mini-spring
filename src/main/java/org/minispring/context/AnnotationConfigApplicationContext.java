package org.minispring.context;

import org.minispring.annotation.Component;
import org.minispring.beans.BeanDefinition;
import org.minispring.beans.BeansException;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 注解配置应用上下文 - 支持基于注解的配置
 */
public class AnnotationConfigApplicationContext extends AbstractApplicationContext {

    private final List<String> basePackages;

    public AnnotationConfigApplicationContext(String... basePackages) {
        super();
        this.basePackages = new ArrayList<>();
        for (String pkg : basePackages) {
            this.basePackages.add(pkg);
        }
        // 刷新容器
        refresh();
    }

    @Override
    public void refresh() throws BeansException {
        // 1. 扫描包并注册Bean定义
        scanAndRegisterBeans();

        // 2. 调用父类的refresh方法
        super.refresh();
    }

    /**
     * 扫描包并注册Bean定义
     */
    protected void scanAndRegisterBeans() {
        for (String basePackage : basePackages) {
            scanPackage(basePackage);
        }
    }

    /**
     * 扫描指定包
     */
    private void scanPackage(String basePackage) {
        try {
            String path = basePackage.replace('.', '/');
            Enumeration<URL> resources = getClass().getClassLoader().getResources(path);

            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                if (resource.getProtocol().equals("file")) {
                    // 文件系统
                    File directory = new File(resource.toURI());
                    scanDirectory(directory, basePackage);
                } else if (resource.getProtocol().equals("jar")) {
                    // JAR文件
                    scanJar(resource, basePackage);
                }
            }
        } catch (Exception e) {
            throw new BeansException("Failed to scan package: " + basePackage, e);
        }
    }

    /**
     * 扫描目录
     */
    private void scanDirectory(File directory, String packageName) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, packageName + "." + file.getName());
            } else if (file.getName().endsWith(".class")) {
                String className = packageName + "." + file.getName().substring(0, file.getName().length() - 6);
                registerBeanFromClass(className);
            }
        }
    }

    /**
     * 扫描JAR文件
     */
    private void scanJar(URL jarUrl, String basePackage) throws Exception {
        String jarPath = jarUrl.getFile().substring(5, jarUrl.getFile().indexOf("!"));
        JarFile jarFile = new JarFile(jarPath);
        String packagePath = basePackage.replace('.', '/') + "/";

        Enumeration<JarEntry> entries = jarFile.entries();
        while (entries.hasMoreElements()) {
            JarEntry entry = entries.nextElement();
            String entryName = entry.getName();

            if (entryName.startsWith(packagePath) && entryName.endsWith(".class")) {
                String className = entryName.replace('/', '.').substring(0, entryName.length() - 6);
                registerBeanFromClass(className);
            }
        }
        jarFile.close();
    }

    /**
     * 从类注册Bean
     */
    private void registerBeanFromClass(String className) {
        try {
            Class<?> clazz = Class.forName(className);

            // 检查是否有@Component注解或元注解（包括@Service、@Repository等）
            if (hasComponentAnnotation(clazz)) {
                // 获取Bean名称（默认为类名首字母小写）
                String beanName = getBeanName(clazz);
                BeanDefinition beanDefinition = new BeanDefinition(className);
                beanFactory.registerBeanDefinition(beanName, beanDefinition);
            }
        } catch (ClassNotFoundException e) {
            // 忽略无法加载的类
        }
    }

    /**
     * 检查类是否有@Component注解或元注解
     */
    private boolean hasComponentAnnotation(Class<?> clazz) {
        // 直接检查@Component
        if (clazz.isAnnotationPresent(Component.class)) {
            return true;
        }

        // 检查所有注解的元注解
        for (java.lang.annotation.Annotation annotation : clazz.getAnnotations()) {
            if (annotation.annotationType().isAnnotationPresent(Component.class)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 获取Bean名称
     */
    private String getBeanName(Class<?> clazz) {
        // 检查是否有@Component注解并指定了value
        Component component = clazz.getAnnotation(Component.class);
        if (component != null && !component.value().isEmpty()) {
            return component.value();
        }
        // 默认使用类名首字母小写
        String simpleName = clazz.getSimpleName();
        return simpleName.substring(0, 1).toLowerCase() + simpleName.substring(1);
    }
}
