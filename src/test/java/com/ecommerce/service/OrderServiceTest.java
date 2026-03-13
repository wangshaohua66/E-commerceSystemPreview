package com.ecommerce.service;

import com.ecommerce.dao.*;
import com.ecommerce.exception.*;
import com.ecommerce.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("订单服务测试")
class OrderServiceTest {
    
    private OrderService orderService;
    private CartService cartService;
    private UserService userService;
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
        
        UserDao userDao = new UserDao(persistenceManager);
        ProductDao productDao = new ProductDao(persistenceManager);
        CartDao cartDao = new CartDao(persistenceManager);
        OrderDao orderDao = new OrderDao(persistenceManager);
        
        userService = new UserService(userDao, persistenceManager);
        productService = new ProductService(productDao);
        cartService = new CartService(cartDao, productService, persistenceManager, userService);
        orderService = new OrderService(orderDao, cartDao, productService, persistenceManager, userService);
        
        userService.register("testuser", "password");
        userService.login("testuser", "password");
    }
    
    @Test
    @DisplayName("测试创建订单-成功")
    void testCreateOrderSuccess() throws Exception {
        cartService.addToCart("P001", 2);
        cartService.addToCart("P002", 1);
        
        Order order = orderService.createOrder();
        
        assertNotNull(order);
        assertNotNull(order.getOrderId());
        assertEquals("testuser", order.getUsername());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(2, order.getItems().size());
        assertEquals(0, order.getTotalAmount().compareTo(new BigDecimal("6297.00")));
    }
    
    @Test
    @DisplayName("测试创建订单-购物车为空")
    void testCreateOrderEmptyCart() {
        assertThrows(EmptyCartException.class, () -> orderService.createOrder());
    }
    
    @Test
    @DisplayName("测试创建订单-库存不足")
    void testCreateOrderInsufficientStock() throws Exception {
        cartService.addToCart("P003", 3);
        
        assertThrows(InsufficientStockException.class, () -> orderService.createOrder());
    }
    
    @Test
    @DisplayName("测试创建订单后库存扣减")
    void testCreateOrderStockDeduction() throws Exception {
        int initialStock = productService.getStock("P001");
        cartService.addToCart("P001", 3);
        
        orderService.createOrder();
        
        assertEquals(initialStock - 3, productService.getStock("P001"));
    }
    
    @Test
    @DisplayName("测试创建订单后购物车清空")
    void testCreateOrderCartCleared() throws Exception {
        cartService.addToCart("P001", 2);
        orderService.createOrder();
        
        ShoppingCart cart = cartService.getCart();
        assertTrue(cart.isEmpty());
    }
    
    @Test
    @DisplayName("测试获取用户订单列表")
    void testGetUserOrders() throws Exception {
        cartService.addToCart("P001", 1);
        orderService.createOrder();
        
        List<Order> orders = orderService.getUserOrders();
        assertEquals(1, orders.size());
    }
    
    @Test
    @DisplayName("测试取消订单-成功")
    void testCancelOrderSuccess() throws Exception {
        cartService.addToCart("P001", 2);
        Order order = orderService.createOrder();
        
        orderService.cancelOrder(order.getOrderId());
        
        Order cancelledOrder = orderService.getOrderByOrderId(order.getOrderId());
        assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());
    }
    
    @Test
    @DisplayName("测试取消订单-恢复库存")
    void testCancelOrderRestoreStock() throws Exception {
        int initialStock = productService.getStock("P001");
        cartService.addToCart("P001", 3);
        Order order = orderService.createOrder();
        
        assertEquals(initialStock - 3, productService.getStock("P001"));
        
        orderService.cancelOrder(order.getOrderId());
        
        assertEquals(initialStock, productService.getStock("P001"));
    }
    
    @Test
    @DisplayName("测试取消订单-订单不存在")
    void testCancelOrderNotFound() {
        assertThrows(OrderNotFoundException.class, () -> 
            orderService.cancelOrder("ORD99999"));
    }
    
    @Test
    @DisplayName("测试取消订单-订单已取消")
    void testCancelOrderAlreadyCancelled() throws Exception {
        cartService.addToCart("P001", 1);
        Order order = orderService.createOrder();
        orderService.cancelOrder(order.getOrderId());
        
        assertThrows(OrderCannotBeCancelledException.class, () -> 
            orderService.cancelOrder(order.getOrderId()));
    }
    
    @Test
    @DisplayName("测试未登录操作订单")
    void testOrderNotLoggedIn() {
        userService.logout();
        assertThrows(NotLoggedInException.class, () -> orderService.createOrder());
        assertThrows(NotLoggedInException.class, () -> orderService.getUserOrders());
    }
    
    @Test
    @DisplayName("测试订单号唯一性")
    void testOrderUniqueId() throws Exception {
        cartService.addToCart("P001", 1);
        Order order1 = orderService.createOrder();
        
        cartService.addToCart("P002", 1);
        Order order2 = orderService.createOrder();
        
        assertNotEquals(order1.getOrderId(), order2.getOrderId());
    }
}
