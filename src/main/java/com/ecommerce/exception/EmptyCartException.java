package com.ecommerce.exception;

public class EmptyCartException extends EcommerceException {
    public EmptyCartException() {
        super("购物车为空，无法下单");
    }
}
