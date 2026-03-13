package com.ecommerce.service;

import com.ecommerce.dao.DataPersistenceManager;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("商品服务测试")
class ProductServiceTest {
    
    private ProductService productService;
    private DataPersistenceManager persistenceManager;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() throws Exception {
        File dataDir = tempDir.toFile();
        System.setProperty("user.dir", dataDir.getAbsolutePath());
        
        persistenceManager = new DataPersistenceManager();
        persistenceManager.loadData();
        
        ProductDao productDao = new ProductDao(persistenceManager);
        productService = new ProductService(productDao);
    }
    
    @Test
    @DisplayName("测试获取所有商品")
    void testGetAllProducts() {
        List<Product> products = productService.getAllProducts();
        assertEquals(3, products.size());
    }
    
    @Test
    @DisplayName("测试根据ID获取商品-成功")
    void testGetProductByIdSuccess() throws Exception {
        Product product = productService.getProductById("P001");
        assertNotNull(product);
        assertEquals("手机", product.getName());
        assertEquals(new BigDecimal("2999.00"), product.getPrice());
        assertEquals(10, product.getStock());
    }
    
    @Test
    @DisplayName("测试根据ID获取商品-不存在")
    void testGetProductByIdNotFound() {
        assertThrows(ProductNotFoundException.class, () -> 
            productService.getProductById("P999"));
    }
    
    @Test
    @DisplayName("测试检查库存-充足")
    void testCheckStockSufficient() throws Exception {
        assertTrue(productService.checkStock("P001", 5));
        assertTrue(productService.checkStock("P001", 10));
    }
    
    @Test
    @DisplayName("测试检查库存-不足")
    void testCheckStockInsufficient() throws Exception {
        assertFalse(productService.checkStock("P001", 15));
    }
    
    @Test
    @DisplayName("测试获取库存")
    void testGetStock() throws Exception {
        assertEquals(10, productService.getStock("P001"));
        assertEquals(5, productService.getStock("P002"));
        assertEquals(2, productService.getStock("P003"));
    }
    
    @Test
    @DisplayName("测试更新库存-减少")
    void testUpdateStockDecrease() throws Exception {
        productService.updateStock("P001", -3);
        assertEquals(7, productService.getStock("P001"));
    }
    
    @Test
    @DisplayName("测试更新库存-增加")
    void testUpdateStockIncrease() throws Exception {
        productService.updateStock("P001", 5);
        assertEquals(15, productService.getStock("P001"));
    }
}
