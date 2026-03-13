package com.ecommerce.exception;

/**
 * 电商系统基础异常类
 */
public class ECommerceException extends Exception {
    public ECommerceException(String message) {
        super(message);
    }
    
    public ECommerceException(String message, Throwable cause) {
        super(message, cause);
    }
}
