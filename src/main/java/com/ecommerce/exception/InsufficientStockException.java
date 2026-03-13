package com.ecommerce.exception;

public class InsufficientStockException extends EcommerceException {
    public InsufficientStockException(String productName, int available, int requested) {
        super(String.format("库存不足: %s, 可用库存=%d, 请求数量=%d", productName, available, requested));
    }
}
