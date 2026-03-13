package com.ecommerce.model;

import org.junit.Test;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class OrderTest {
    
    @Test
    public void testOrderConstructorAndGetters() {
        LocalDateTime now = LocalDateTime.now();
        List<OrderItem> items = Arrays.asList(
            new OrderItem("P001", "手机", 2999.99, 1)
        );
        Order order = new Order("O001", "testuser", now, Order.OrderStatus.PENDING_PAYMENT, 2999.99, items);
        assertEquals("O001", order.getOrderId());
        assertEquals("testuser", order.getUsername());
        assertEquals(now, order.getOrderTime());
        assertEquals(Order.OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(2999.99, order.getTotalAmount(), 0.001);
        assertEquals(1, order.getItems().size());
    }
    
    @Test
    public void testGetStatusDisplay() {
        LocalDateTime now = LocalDateTime.now();
        Order pending = new Order("O001", "testuser", now, Order.OrderStatus.PENDING_PAYMENT, 100.00, null);
        Order cancelled = new Order("O002", "testuser", now, Order.OrderStatus.CANCELLED, 100.00, null);
        assertEquals("待支付", pending.getStatusDisplay());
        assertEquals("已取消", cancelled.getStatusDisplay());
    }
    
    @Test
    public void testSetStatus() {
        LocalDateTime now = LocalDateTime.now();
        Order order = new Order("O001", "testuser", now, Order.OrderStatus.PENDING_PAYMENT, 100.00, null);
        order.setStatus(Order.OrderStatus.CANCELLED);
        assertEquals(Order.OrderStatus.CANCELLED, order.getStatus());
        assertEquals("已取消", order.getStatusDisplay());
    }
}
