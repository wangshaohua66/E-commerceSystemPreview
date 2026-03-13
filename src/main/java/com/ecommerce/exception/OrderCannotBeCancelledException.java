package com.ecommerce.exception;

public class OrderCannotBeCancelledException extends EcommerceException {
    public OrderCannotBeCancelledException(String orderId, String status) {
        super("订单无法取消: " + orderId + ", 当前状态: " + status);
    }
}
