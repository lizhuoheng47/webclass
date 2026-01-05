package com.knowledgegraph.common.util;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 安全工具类，提供密码加密和匹配功能
 */
public class SecurityUtil {

    /**
     * 对密码进行 BCrypt 哈希加密
     * 
     * @param password 明文密码
     * @return 加密后的哈希值
     */
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    /**
     * 验证明文密码是否与哈希值匹配
     * 
     * @param password 明文密码
     * @param hashed   哈希后的密码
     * @return 匹配返回 true，否则返回 false
     */
    public static boolean matches(String password, String hashed) {
        try {
            return BCrypt.checkpw(password, hashed);
        } catch (Exception e) {
            return false;
        }
    }
}
