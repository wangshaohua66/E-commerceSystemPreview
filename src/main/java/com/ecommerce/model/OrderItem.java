package com.ecommerce.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单项实体类（订单快照）
 */
public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String productId;
    private String productName;
    private BigDecimal unitPrice;
    private int quantity;
    
    public OrderItem() {}
    
    public OrderItem(String productId, String productName, BigDecimal unitPrice, int quantity) {
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }
    
    public String getProductId() {
        return productId;
    }
    
    public void setProductId(String productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    /**
     * 计算小计金额
     */
    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    @Override
    public String toString() {
        return String.format("OrderItem{productId='%s', productName='%s', unitPrice=%.2f, quantity=%d, subtotal=%.2f}",
                productId, productName, unitPrice, quantity, getSubtotal());
    }
}
