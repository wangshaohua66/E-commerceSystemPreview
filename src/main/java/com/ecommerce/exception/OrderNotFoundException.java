package com.ecommerce.exception;

public class OrderNotFoundException extends EcommerceException {
    public OrderNotFoundException(String orderId) {
        super("订单不存在: " + orderId);
    }
}
