package com.ecommerce.exception;

public class AuthenticationFailedException extends EcommerceException {
    public AuthenticationFailedException() {
        super("用户名或密码错误");
    }
}
