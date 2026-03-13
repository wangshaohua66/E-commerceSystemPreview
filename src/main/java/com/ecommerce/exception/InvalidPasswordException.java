package com.ecommerce.exception;

/**
 * 密码错误异常
 */
public class InvalidPasswordException extends ECommerceException {
    public InvalidPasswordException() {
        super("密码错误");
    }
}
