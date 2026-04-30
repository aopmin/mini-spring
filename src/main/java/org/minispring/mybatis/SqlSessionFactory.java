package org.minispring.mybatis;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * SqlSessionFactory - 管理数据库连接
 */
public class SqlSessionFactory {
    private String url;
    private String username;
    private String password;

    public SqlSessionFactory(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    /**
     * 创建SqlSession
     */
    public SqlSession openSession() {
        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            return new SqlSession(connection);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create SQL session", e);
        }
    }

    /**
     * 静态工厂方法，方便快速创建
     */
    public static SqlSessionFactory create(String url, String username, String password) {
        return new SqlSessionFactory(url, username, password);
    }
}
