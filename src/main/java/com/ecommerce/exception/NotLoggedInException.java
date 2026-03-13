package com.ecommerce.exception;

public class NotLoggedInException extends EcommerceException {
    public NotLoggedInException() {
        super("请先登录");
    }
}
