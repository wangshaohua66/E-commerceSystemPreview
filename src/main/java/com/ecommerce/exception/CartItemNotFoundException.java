package com.ecommerce.exception;

public class CartItemNotFoundException extends EcommerceException {
    public CartItemNotFoundException(String productId) {
        super("购物车中没有该商品: " + productId);
    }
}
