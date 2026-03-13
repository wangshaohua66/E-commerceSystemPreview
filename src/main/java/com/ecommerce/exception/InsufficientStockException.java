package com.ecommerce.exception;

/**
 * 库存不足异常
 */
public class InsufficientStockException extends ECommerceException {
    public InsufficientStockException(String productName, int available, int requested) {
        super(String.format("商品 '%s' 库存不足，当前库存: %d，请求数量: %d", 
                productName, available, requested));
    }
}
