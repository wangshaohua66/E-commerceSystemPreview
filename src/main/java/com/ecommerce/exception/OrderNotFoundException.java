package com.ecommerce.exception;

/**
 * 订单不存在异常
 */
public class OrderNotFoundException extends ECommerceException {
    public OrderNotFoundException(String orderId) {
        super("订单 '" + orderId + "' 不存在");
    }
}
