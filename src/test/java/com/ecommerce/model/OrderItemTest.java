package com.ecommerce.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class OrderItemTest {
    
    @Test
    public void testOrderItemConstructorAndGetters() {
        OrderItem item = new OrderItem("P001", "手机", 2999.99, 2);
        assertEquals("P001", item.getProductId());
        assertEquals("手机", item.getProductName());
        assertEquals(2999.99, item.getPrice(), 0.001);
        assertEquals(2, item.getQuantity());
    }
    
    @Test
    public void testGetSubtotal() {
        OrderItem item = new OrderItem("P001", "手机", 2999.99, 2);
        assertEquals(5999.98, item.getSubtotal(), 0.001);
    }
    
    @Test
    public void testToString() {
        OrderItem item = new OrderItem("P001", "手机", 100.00, 2);
        String expected = "商品: 手机, 数量: 2, 单价: 100.00, 小计: 200.00";
        assertEquals(expected, item.toString());
    }
}
