package com.ecommerce.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum OrderStatus {
        PENDING_PAYMENT, CANCELLED
    }

    private String orderId;
    private String username;
    private LocalDateTime orderTime;
    private OrderStatus status;
    private double totalAmount;
    private List<OrderItem> items;

    public Order() {}

    public Order(String orderId, String username, LocalDateTime orderTime, 
                 OrderStatus status, double totalAmount, List<OrderItem> items) {
        this.orderId = orderId;
        this.username = username;
        this.orderTime = orderTime;
        this.status = status;
        this.totalAmount = totalAmount;
        this.items = items;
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

    public String getStatusDisplay() {
        return status == OrderStatus.PENDING_PAYMENT ? "待支付" : "已取消";
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("订单号: %s, 状态: %s, 总价: %.2f, 下单时间: %s%n", 
                orderId, getStatusDisplay(), totalAmount, orderTime));
        sb.append("商品明细:");
        for (OrderItem item : items) {
            sb.append(String.format("%n  %s", item));
        }
        return sb.toString();
    }
}
