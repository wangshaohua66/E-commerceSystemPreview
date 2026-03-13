package com.ecommerce.exception;

/**
 * 商品不存在异常
 */
public class ProductNotFoundException extends ECommerceException {
    public ProductNotFoundException(String productId) {
        super("商品 '" + productId + "' 不存在");
    }
}
