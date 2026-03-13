package com.ecommerce.integration;

import com.ecommerce.dao.*;
import com.ecommerce.exception.*;
import com.ecommerce.model.*;
import com.ecommerce.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("集成测试")
class IntegrationTest {
    
    private UserService userService;
    private ProductService productService;
    private CartService cartService;
    private OrderService orderService;
    private DataPersistenceManager persistenceManager;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() throws Exception {
        File dataDir = tempDir.toFile();
        System.setProperty("user.dir", dataDir.getAbsolutePath());
        
        persistenceManager = new DataPersistenceManager();
        persistenceManager.loadData();
        
        UserDao userDao = new UserDao(persistenceManager);
        ProductDao productDao = new ProductDao(persistenceManager);
        CartDao cartDao = new CartDao(persistenceManager);
        OrderDao orderDao = new OrderDao(persistenceManager);
        
        userService = new UserService(userDao, persistenceManager);
        productService = new ProductService(productDao);
        cartService = new CartService(cartDao, productService, persistenceManager, userService);
        orderService = new OrderService(orderDao, cartDao, productService, persistenceManager, userService);
    }
    
    @Test
    @DisplayName("完整购物流程测试")
    void testCompleteShoppingFlow() throws Exception {
        userService.register("alice", "123");
        userService.login("alice", "123");
        
        List<Product> products = productService.getAllProducts();
        assertEquals(3, products.size());
        
        cartService.addToCart("P001", 2);
        cartService.addToCart("P002", 5);
        
        ShoppingCart cart = cartService.getCart();
        assertEquals(2, cart.getItems().size());
        
        try {
            cartService.addToCart("P003", 3);
            fail("应该抛出库存不足异常");
        } catch (InsufficientStockException e) {
            assertTrue(e.getMessage().contains("充电器"));
        }
        
        cartService.updateCartItemQuantity("P001", 3);
        
        try {
            cartService.updateCartItemQuantity("P002", 6);
            fail("应该抛出库存不足异常");
        } catch (InsufficientStockException e) {
            CartItem item = cart.findItemByProductId("P002");
            assertEquals(5, item.getQuantity());
        }
        
        Order order = orderService.createOrder();
        assertNotNull(order);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        
        assertEquals(7, productService.getStock("P001"));
        assertEquals(0, productService.getStock("P002"));
        
        assertTrue(cartService.getCart().isEmpty());
        
        List<Order> orders = orderService.getUserOrders();
        assertEquals(1, orders.size());
        
        orderService.cancelOrder(order.getOrderId());
        
        assertEquals(10, productService.getStock("P001"));
        assertEquals(5, productService.getStock("P002"));
        
        Order cancelledOrder = orderService.getOrderByOrderId(order.getOrderId());
        assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());
        
        try {
            orderService.createOrder();
            fail("应该抛出购物车为空异常");
        } catch (EmptyCartException e) {
            assertEquals("购物车为空，无法下单", e.getMessage());
        }
    }
    
    @Test
    @DisplayName("数据持久化测试")
    void testDataPersistence() throws Exception {
        userService.register("bob", "password");
        userService.login("bob", "password");
        
        cartService.addToCart("P001", 2);
        Order order = orderService.createOrder();
        
        persistenceManager.saveData();
        
        DataPersistenceManager newPersistenceManager = new DataPersistenceManager();
        newPersistenceManager.loadData();
        
        UserDao newUserDao = new UserDao(newPersistenceManager);
        assertTrue(newUserDao.existsByUsername("bob"));
        
        ProductDao newProductDao = new ProductDao(newPersistenceManager);
        assertEquals(8, newProductDao.findById("P001").getStock());
        
        OrderDao newOrderDao = new OrderDao(newPersistenceManager);
        List<Order> orders = newOrderDao.findByUsername("bob");
        assertEquals(1, orders.size());
    }
    
    @Test
    @DisplayName("多用户独立购物车测试")
    void testMultipleUsersSeparateCarts() throws Exception {
        userService.register("user1", "pass1");
        userService.register("user2", "pass2");
        
        userService.login("user1", "pass1");
        cartService.addToCart("P001", 2);
        
        userService.logout();
        userService.login("user2", "pass2");
        cartService.addToCart("P002", 3);
        
        ShoppingCart cart2 = cartService.getCart();
        assertEquals(1, cart2.getItems().size());
        assertNull(cart2.findItemByProductId("P001"));
        assertNotNull(cart2.findItemByProductId("P002"));
        
        userService.logout();
        userService.login("user1", "pass1");
        ShoppingCart cart1 = cartService.getCart();
        assertEquals(1, cart1.getItems().size());
        assertNotNull(cart1.findItemByProductId("P001"));
        assertNull(cart1.findItemByProductId("P002"));
    }
    
    @Test
    @DisplayName("并发库存检查测试")
    void testConcurrentStockCheck() throws Exception {
        userService.register("user1", "pass1");
        userService.register("user2", "pass2");
        
        userService.login("user1", "pass1");
        cartService.addToCart("P003", 1);
        
        userService.logout();
        userService.login("user2", "pass2");
        cartService.addToCart("P003", 1);
        
        userService.logout();
        userService.login("user1", "pass1");
        Order order1 = orderService.createOrder();
        
        userService.logout();
        userService.login("user2", "pass2");
        try {
            orderService.createOrder();
            fail("应该抛出库存不足异常");
        } catch (InsufficientStockException e) {
            assertTrue(true);
        }
    }
}
