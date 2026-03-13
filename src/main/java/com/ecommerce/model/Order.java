package com.ecommerce.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单实体类
 */
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum OrderStatus {
        PENDING_PAYMENT("待支付"),
        CANCELLED("已取消");
        
        private final String displayName;
        
        OrderStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    private String orderId;
    private String username;
    private LocalDateTime orderTime;
    private OrderStatus status;
    private BigDecimal totalPrice;
    private List<OrderItem> items;
    
    public Order() {
        this.items = new ArrayList<>();
    }
    
    public Order(String orderId, String username, LocalDateTime orderTime, 
                 OrderStatus status, BigDecimal totalPrice, List<OrderItem> items) {
        this.orderId = orderId;
        this.username = username;
        this.orderTime = orderTime;
        this.status = status;
        this.totalPrice = totalPrice;
        this.items = items != null ? items : new ArrayList<>();
    }
    
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public LocalDateTime getOrderTime() {
        return orderTime;
    }
    
    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }
    
    public OrderStatus getStatus() {
        return status;
    }
    
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public List<OrderItem> getItems() {
        return items;
    }
    
    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
    
    /**
     * 是否可以取消
     */
    public boolean canCancel() {
        return status == OrderStatus.PENDING_PAYMENT;
    }
    
    @Override
    public String toString() {
        return String.format("Order{orderId='%s', username='%s', orderTime=%s, status=%s, totalPrice=%.2f, items=%d}",
                orderId, username, orderTime, status.getDisplayName(), totalPrice, items.size());
    }
}
