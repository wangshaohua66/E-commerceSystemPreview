package com.ecommerce;

import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;
import org.junit.jupiter.api.*;

import java.io.File;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 商品服务测试类
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProductServiceTest {

    private ProductService productService;
    private final String TEST_DIR = "test_data_product_" + System.currentTimeMillis();

    @BeforeAll
    void setUp() throws Exception {
        // 重置DataStore单例
        resetDataStore();
        System.setProperty("data.dir", TEST_DIR);

        // 初始化DataStore
        Class<?> dataStoreClass = Class.forName("com.ecommerce.dao.DataStore");
        Object dataStore = dataStoreClass.getMethod("getInstance").invoke(null);
        dataStoreClass.getMethod("initialize").invoke(dataStore);

        productService = new ProductService();
    }

    @AfterAll
    void tearDown() {
        deleteDirectory(new File(TEST_DIR));
    }

    private void resetDataStore() throws Exception {
        Field instanceField = Class.forName("com.ecommerce.dao.DataStore").getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, null);
    }

    private void deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        dir.delete();
    }

    @Test
    @DisplayName("测试获取所有商品")
    void testGetAllProducts() {
        List<Product> products = productService.getAllProducts();
        assertEquals(3, products.size());
    }

    @Test
    @DisplayName("测试根据ID获取商品")
    void testGetProductById() {
        Product product = productService.getProduct("P001");
        assertNotNull(product);
        assertEquals("手机", product.getName());
        assertEquals(new BigDecimal("2999.00"), product.getPrice());
        assertEquals(10, product.getStock());
    }

    @Test
    @DisplayName("测试获取不存在的商品")
    void testGetNonExistentProduct() {
        Product product = productService.getProduct("P999");
        assertNull(product);
    }

    @Test
    @DisplayName("测试库存检查-库存充足")
    void testCheckStockSufficient() {
        assertTrue(productService.checkStock("P001", 5));
        assertTrue(productService.checkStock("P001", 10));
    }

    @Test
    @DisplayName("测试库存检查-库存不足")
    void testCheckStockInsufficient() {
        assertFalse(productService.checkStock("P001", 11));
        assertFalse(productService.checkStock("P002", 6));
    }

    @Test
    @DisplayName("测试减少库存成功")
    void testDecreaseStockSuccess() {
        int initialStock = productService.getStock("P001");
        boolean result = productService.decreaseStock("P001", 3);
        assertTrue(result);
        assertEquals(initialStock - 3, productService.getStock("P001"));

        // 恢复库存
        productService.increaseStock("P001", 3);
    }

    @Test
    @DisplayName("测试减少库存失败-库存不足")
    void testDecreaseStockInsufficient() {
        boolean result = productService.decreaseStock("P003", 100);
        assertFalse(result);
    }

    @Test
    @DisplayName("测试增加库存")
    void testIncreaseStock() {
        int initialStock = productService.getStock("P001");
        productService.increaseStock("P001", 5);
        assertEquals(initialStock + 5, productService.getStock("P001"));

        // 恢复库存
        productService.decreaseStock("P001", 5);
    }

    @Test
    @DisplayName("测试默认商品数据")
    void testDefaultProducts() {
        Product phone = productService.getProduct("P001");
        Product earphone = productService.getProduct("P002");
        Product charger = productService.getProduct("P003");

        assertNotNull(phone);
        assertNotNull(earphone);
        assertNotNull(charger);

        assertEquals("手机", phone.getName());
        assertEquals("耳机", earphone.getName());
        assertEquals("充电器", charger.getName());

        assertEquals(new BigDecimal("2999.00"), phone.getPrice());
        assertEquals(new BigDecimal("299.00"), earphone.getPrice());
        assertEquals(new BigDecimal("59.00"), charger.getPrice());

        assertEquals(10, phone.getStock());
        assertEquals(5, earphone.getStock());
        assertEquals(2, charger.getStock());
    }
}
