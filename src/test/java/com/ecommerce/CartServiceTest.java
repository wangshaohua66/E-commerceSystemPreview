package com.ecommerce;

import com.ecommerce.exception.*;
import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.service.CartService;
import com.ecommerce.service.UserService;
import org.junit.jupiter.api.*;

import java.io.File;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 购物车服务测试类
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CartServiceTest {

    private CartService cartService;
    private UserService userService;
    private final String TEST_DIR = "test_data_cart_" + System.currentTimeMillis();
    private final String TEST_USER = "cartuser";

    @BeforeAll
    void setUp() throws Exception {
        // 重置DataStore单例
        resetDataStore();
        System.setProperty("data.dir", TEST_DIR);

        // 初始化DataStore
        Class<?> dataStoreClass = Class.forName("com.ecommerce.dao.DataStore");
        Object dataStore = dataStoreClass.getMethod("getInstance").invoke(null);
        dataStoreClass.getMethod("initialize").invoke(dataStore);

        userService = new UserService();
        cartService = new CartService();

        // 注册测试用户
        userService.register(TEST_USER, "password123");
    }

    @BeforeEach
    void clearCart() {
        // 清空购物车
        Cart cart = cartService.viewCart(TEST_USER);
        cart.clear();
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
    @DisplayName("测试添加商品到购物车")
    void testAddToCart() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 2);

        Cart cart = cartService.viewCart(TEST_USER);
        assertFalse(cart.isEmpty());
        assertEquals(1, cart.getItemList().size());
        assertEquals(2, cart.getQuantity("P001"));
    }

    @Test
    @DisplayName("测试添加相同商品-数量累加")
    void testAddSameProductAccumulates() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 2);
        cartService.addToCart(TEST_USER, "P001", 3);

        Cart cart = cartService.viewCart(TEST_USER);
        assertEquals(5, cart.getQuantity("P001"));
    }

    @Test
    @DisplayName("测试添加商品-库存不足")
    void testAddToCartInsufficientStock() {
        assertThrows(InsufficientStockException.class, () -> {
            cartService.addToCart(TEST_USER, "P001", 100);
        });
    }

    @Test
    @DisplayName("测试添加不存在的商品")
    void testAddNonExistentProduct() {
        assertThrows(ProductNotFoundException.class, () -> {
            cartService.addToCart(TEST_USER, "P999", 1);
        });
    }

    @Test
    @DisplayName("测试添加商品-数量必须大于0")
    void testAddToCartInvalidQuantity() {
        assertThrows(ECommerceException.class, () -> {
            cartService.addToCart(TEST_USER, "P001", 0);
        });

        assertThrows(ECommerceException.class, () -> {
            cartService.addToCart(TEST_USER, "P001", -1);
        });
    }

    @Test
    @DisplayName("测试修改购物车商品数量")
    void testUpdateQuantity() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 2);
        cartService.updateQuantity(TEST_USER, "P001", 5);

        Cart cart = cartService.viewCart(TEST_USER);
        assertEquals(5, cart.getQuantity("P001"));
    }

    @Test
    @DisplayName("测试修改数量为0-移除商品")
    void testUpdateQuantityToZero() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 2);
        cartService.updateQuantity(TEST_USER, "P001", 0);

        Cart cart = cartService.viewCart(TEST_USER);
        assertTrue(cart.isEmpty());
    }

    @Test
    @DisplayName("测试修改数量-库存不足")
    void testUpdateQuantityInsufficientStock() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 2);

        assertThrows(InsufficientStockException.class, () -> {
            cartService.updateQuantity(TEST_USER, "P001", 100);
        });

        // 验证数量未改变
        Cart cart = cartService.viewCart(TEST_USER);
        assertEquals(2, cart.getQuantity("P001"));
    }

    @Test
    @DisplayName("测试修改数量-负数")
    void testUpdateQuantityNegative() {
        assertThrows(ECommerceException.class, () -> {
            cartService.updateQuantity(TEST_USER, "P001", -1);
        });
    }

    @Test
    @DisplayName("测试从购物车移除商品")
    void testRemoveFromCart() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 2);
        cartService.addToCart(TEST_USER, "P002", 3);

        cartService.removeFromCart(TEST_USER, "P001");

        Cart cart = cartService.viewCart(TEST_USER);
        assertEquals(1, cart.getItemList().size());
        assertEquals(0, cart.getQuantity("P001"));
        assertEquals(3, cart.getQuantity("P002"));
    }

    @Test
    @DisplayName("测试移除不存在的商品")
    void testRemoveNonExistentProduct() {
        assertThrows(ECommerceException.class, () -> {
            cartService.removeFromCart(TEST_USER, "P001");
        });
    }

    @Test
    @DisplayName("测试清空购物车")
    void testClearCart() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 2);
        cartService.addToCart(TEST_USER, "P002", 3);

        cartService.clearCart(TEST_USER);

        Cart cart = cartService.viewCart(TEST_USER);
        assertTrue(cart.isEmpty());
    }

    @Test
    @DisplayName("测试查看购物车")
    void testViewCart() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 2);
        cartService.addToCart(TEST_USER, "P002", 3);

        Cart cart = cartService.viewCart(TEST_USER);
        List<CartItem> items = cart.getItemList();

        assertEquals(2, items.size());
        assertEquals(2, cart.getQuantity("P001"));
        assertEquals(3, cart.getQuantity("P002"));
    }

    @Test
    @DisplayName("测试购物车总价计算")
    void testCartTotalPrice() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 2); // 2999 * 2 = 5998
        cartService.addToCart(TEST_USER, "P002", 1); // 299 * 1 = 299

        Cart cart = cartService.viewCart(TEST_USER);
        assertEquals(0, cart.getTotalPrice().compareTo(new java.math.BigDecimal("6297.00")));
    }

    @Test
    @DisplayName("测试购物车为空检查")
    void testIsCartEmpty() throws ECommerceException {
        assertTrue(cartService.isCartEmpty(TEST_USER));

        cartService.addToCart(TEST_USER, "P001", 1);
        assertFalse(cartService.isCartEmpty(TEST_USER));
    }
}
