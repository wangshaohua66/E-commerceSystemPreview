package com.ecommerce.exception;

/**
 * 用户不存在异常
 */
public class UserNotFoundException extends ECommerceException {
    public UserNotFoundException(String username) {
        super("用户 '" + username + "' 不存在");
    }
}
