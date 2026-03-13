package com.ecommerce.exception;

/**
 * 购物车为空异常
 */
public class CartEmptyException extends ECommerceException {
    public CartEmptyException() {
        super("购物车为空，无法下单");
    }
}
