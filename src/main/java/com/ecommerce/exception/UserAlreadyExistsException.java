package com.ecommerce.exception;

public class UserAlreadyExistsException extends EcommerceException {
    public UserAlreadyExistsException(String username) {
        super("用户名已存在: " + username);
    }
}
