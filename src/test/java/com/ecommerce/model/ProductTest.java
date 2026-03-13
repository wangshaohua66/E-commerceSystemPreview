package com.ecommerce.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ProductTest {
    
    @Test
    public void testProductConstructorAndGetters() {
        Product product = new Product("P001", "手机", 2999.99, 10);
        assertEquals("P001", product.getProductId());
        assertEquals("手机", product.getName());
        assertEquals(2999.99, product.getPrice(), 0.001);
        assertEquals(10, product.getStock());
    }
    
    @Test
    public void testProductSetters() {
        Product product = new Product();
        product.setProductId("P002");
        product.setName("电脑");
        product.setPrice(5999.99);
        product.setStock(5);
        assertEquals("P002", product.getProductId());
        assertEquals("电脑", product.getName());
        assertEquals(5999.99, product.getPrice(), 0.001);
        assertEquals(5, product.getStock());
    }
    
    @Test
    public void testToString() {
        Product product = new Product("P001", "手机", 2999.99, 10);
        String expected = "ID: P001, 名称: 手机, 价格: 2999.99, 库存: 10";
        assertEquals(expected, product.toString());
    }
}
