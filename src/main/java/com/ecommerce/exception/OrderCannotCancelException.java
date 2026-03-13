package com.ecommerce.exception;

/**
 * 订单无法取消异常
 */
public class OrderCannotCancelException extends ECommerceException {
    public OrderCannotCancelException(String orderId, String status) {
        super(String.format("订单 '%s' 无法取消，当前状态: %s", orderId, status));
    }
}
