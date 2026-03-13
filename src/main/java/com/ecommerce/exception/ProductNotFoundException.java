package com.ecommerce.exception;

public class ProductNotFoundException extends EcommerceException {
    public ProductNotFoundException(String productId) {
        super("商品不存在: " + productId);
    }
}
