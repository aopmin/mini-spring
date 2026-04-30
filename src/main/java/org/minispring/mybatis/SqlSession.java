package org.minispring.mybatis;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SqlSession - 执行SQL操作
 */
public class SqlSession {
    private Connection connection;

    public SqlSession(Connection connection) {
        this.connection = connection;
    }

    /**
     * 执行查询，返回单个对象
     */
    public <T> T selectOne(String sql, Class<T> resultType, Object... params) {
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            setParameters(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToObject(rs, resultType);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Query failed: " + sql, e);
        }
    }

    /**
     * 执行查询，返回对象列表
     */
    public <T> List<T> selectList(String sql, Class<T> resultType, Object... params) {
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            setParameters(stmt, params);
            try (ResultSet rs = stmt.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(mapResultSetToObject(rs, resultType));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Query failed: " + sql, e);
        }
    }

    /**
     * 执行更新/插入/删除操作
     */
    public int update(String sql, Object... params) {
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            setParameters(stmt, params);
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Update failed: " + sql, e);
        }
    }

    /**
     * 获取Mapper接口的实现
     */
    @SuppressWarnings("unchecked")
    public <T> T getMapper(Class<T> mapperInterface) {
        return (T) java.lang.reflect.Proxy.newProxyInstance(
                mapperInterface.getClassLoader(),
                new Class<?>[]{mapperInterface},
                new MapperInvocationHandler(this, mapperInterface)
        );
    }

    /**
     * 提交事务
     */
    public void commit() {
        try {
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException("Commit failed", e);
        }
    }

    /**
     * 回滚事务
     */
    public void rollback() {
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException("Rollback failed", e);
        }
    }

    /**
     * 关闭连接
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Close connection failed", e);
        }
    }

    /**
     * 设置SQL参数
     */
    private void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }

    /**
     * 将ResultSet映射为对象
     */
    private <T> T mapResultSetToObject(ResultSet rs, Class<T> resultType) {
        try {
            T instance = resultType.newInstance();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnName(i);
                Object value = rs.getObject(i);

                // 尝试通过setter方法设置属性
                String setterName = "set" + capitalize(columnName);
                try {
                    Method setter = findSetter(resultType, setterName, value != null ? value.getClass() : Object.class);
                    if (setter != null) {
                        setter.invoke(instance, value);
                    }
                } catch (Exception e) {
                    // 如果setter不存在，尝试直接设置字段
                    try {
                        Field field = resultType.getDeclaredField(columnName);
                        field.setAccessible(true);
                        field.set(instance, value);
                    } catch (NoSuchFieldException ignored) {
                        // 字段不存在，忽略
                    }
                }
            }
            return instance;
        } catch (Exception e) {
            throw new RuntimeException("Failed to map ResultSet to object", e);
        }
    }

    /**
     * 查找setter方法
     */
    private Method findSetter(Class<?> clazz, String setterName, Class<?> paramType) {
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.getName().equals(setterName) && method.getParameterCount() == 1) {
                Class<?> param = method.getParameterTypes()[0];
                if (param.isAssignableFrom(paramType) || paramType.isAssignableFrom(param)) {
                    return method;
                }
            }
        }
        return null;
    }

    /**
     * 首字母大写
     */
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
