package com.ecommerce.exception;

/**
 * 未登录异常
 */
public class NotLoggedInException extends ECommerceException {
    public NotLoggedInException() {
        super("请先登录");
    }
}
