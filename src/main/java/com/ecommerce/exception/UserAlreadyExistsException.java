package com.ecommerce.exception;

/**
 * 用户已存在异常
 */
public class UserAlreadyExistsException extends ECommerceException {
    public UserAlreadyExistsException(String username) {
        super("用户名 '" + username + "' 已存在");
    }
}
