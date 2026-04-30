package org.minispring.test;

import org.minispring.annotation.Repository;

/**
 * 用户数据访问层
 */
@Repository
public class UserRepository {

    public void saveUser(String username) {
        System.out.println("保存用户: " + username);
    }

    public String findUser(String username) {
        return "用户: " + username;
    }
}
