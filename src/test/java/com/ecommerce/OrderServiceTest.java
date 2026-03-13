package com.ecommerce;

import com.ecommerce.exception.*;
import com.ecommerce.model.*;
import com.ecommerce.service.*;
import org.junit.jupiter.api.*;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 订单服务测试类
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class OrderServiceTest {

    private OrderService orderService;
    private CartService cartService;
    private UserService userService;
    private ProductService productService;
    private final String TEST_DIR = "test_data_order_" + System.currentTimeMillis();
    private final String TEST_USER = "orderuser";

    @BeforeAll
    void setUp() throws Exception {
        // 重置DataStore单例
        resetDataStore();
        System.setProperty("data.dir", TEST_DIR);

        // 初始化DataStore
        Class<?> dataStoreClass = Class.forName("com.ecommerce.dao.DataStore");
        Object dataStore = dataStoreClass.getMethod("getInstance").invoke(null);
        dataStoreClass.getMethod("initialize").invoke(dataStore);

        orderService = new OrderService();
        cartService = new CartService();
        userService = new UserService();
        productService = new ProductService();

        // 注册测试用户
        userService.register(TEST_USER, "password123");
    }

    @BeforeEach
    void clearCart() {
        Cart cart = cartService.viewCart(TEST_USER);
        cart.clear();

        // 恢复库存
        Product phone = productService.getProduct("P001");
        Product earphone = productService.getProduct("P002");
        if (phone != null) phone.setStock(10);
        if (earphone != null) earphone.setStock(5);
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
    @DisplayName("测试创建订单成功")
    void testCreateOrderSuccess() throws ECommerceException {
        // 添加商品到购物车
        cartService.addToCart(TEST_USER, "P001", 2);
        cartService.addToCart(TEST_USER, "P002", 1);

        // 创建订单
        com.ecommerce.model.Order order = orderService.createOrder(TEST_USER);

        assertNotNull(order);
        assertNotNull(order.getOrderId());
        assertEquals(TEST_USER, order.getUsername());
        assertEquals(com.ecommerce.model.Order.OrderStatus.PENDING_PAYMENT, order.getStatus());
        assertEquals(2, order.getItems().size());

        // 验证库存已扣减
        assertEquals(8, productService.getStock("P001"));
        assertEquals(4, productService.getStock("P002"));

        // 验证购物车已清空
        assertTrue(cartService.isCartEmpty(TEST_USER));
    }

    @Test
    @DisplayName("测试创建订单失败-购物车为空")
    void testCreateOrderEmptyCart() {
        assertThrows(CartEmptyException.class, () -> {
            orderService.createOrder(TEST_USER);
        });
    }

    @Test
    @DisplayName("测试创建订单失败-库存不足")
    void testCreateOrderInsufficientStock() throws ECommerceException {
        // 添加超过库存的商品
        cartService.addToCart(TEST_USER, "P001", 5);

        // 手动减少库存，使库存不足
        Product product = productService.getProduct("P001");
        product.setStock(3);

        assertThrows(ECommerceException.class, () -> {
            orderService.createOrder(TEST_USER);
        });

        // 验证购物车未被清空
        assertFalse(cartService.isCartEmpty(TEST_USER));
    }

    @Test
    @DisplayName("测试获取用户订单列表")
    void testGetUserOrders() throws ECommerceException {
        // 先清空之前的订单
        cartService.addToCart(TEST_USER, "P001", 1);
        com.ecommerce.model.Order order = orderService.createOrder(TEST_USER);

        java.util.List<com.ecommerce.model.Order> orders = orderService.getUserOrders(TEST_USER);
        assertFalse(orders.isEmpty());

        // 验证包含刚创建的订单
        boolean found = orders.stream()
                .anyMatch(o -> o.getOrderId().equals(order.getOrderId()));
        assertTrue(found);
    }

    @Test
    @DisplayName("测试根据ID获取订单")
    void testGetOrderById() throws ECommerceException {
        cartService.addToCart(TEST_USER, "P001", 1);
        com.ecommerce.model.Order createdOrder = orderService.createOrder(TEST_USER);

        com.ecommerce.model.Order retrievedOrder = orderService.getOrder(createdOrder.getOrderId());
        assertNotNull(retrievedOrder);
        assertEquals(createdOrder.getOrderId(), retrievedOrder.getOrderId());
    }

    @Test
    @DisplayName("测试取消订单成功")
    void testCancelOrderSuccess() throws ECommerceException {
        // 先恢复库存
        Product phone = productService.getProduct("P001");
        phone.setStock(10);

        cartService.addToCart(TEST_USER, "P001", 3);
        com.ecommerce.model.Order order = orderService.createOrder(TEST_USER);

        int stockAfterOrder = productService.getStock("P001");
        assertEquals(7, stockAfterOrder);

        // 取消订单
        orderService.cancelOrder(TEST_USER, order.getOrderId());

        // 验证订单状态
        com.ecommerce.model.Order cancelledOrder = orderService.getOrder(order.getOrderId());
        assertEquals(com.ecommerce.model.Order.OrderStatus.CANCELLED, cancelledOrder.getStatus());

        // 验证库存已恢复
        assertEquals(10, productService.getStock("P001"));
    }

    @Test
    @DisplayName("测试取消订单失败-订单不存在")
    void testCancelOrderNotFound() {
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.cancelOrder(TEST_USER, "NONEXISTENT");
        });
    }

    @Test
    @DisplayName("测试取消订单失败-订单已取消")
    void testCancelAlreadyCancelledOrder() throws ECommerceException {
        // 恢复库存
        Product phone = productService.getProduct("P001");
        phone.setStock(10);

        cartService.addToCart(TEST_USER, "P001", 1);
        com.ecommerce.model.Order order = orderService.createOrder(TEST_USER);

        // 第一次取消
        orderService.cancelOrder(TEST_USER, order.getOrderId());

        // 再次取消应该失败
        assertThrows(OrderCannotCancelException.class, () -> {
            orderService.cancelOrder(TEST_USER, order.getOrderId());
        });
    }

    @Test
    @DisplayName("测试取消订单失败-无权操作")
    void testCancelOrderUnauthorized() throws ECommerceException {
        // 注册另一个用户
        userService.register("otheruser", "password123");

        // 恢复库存
        Product phone = productService.getProduct("P001");
        phone.setStock(10);

        cartService.addToCart(TEST_USER, "P001", 1);
        com.ecommerce.model.Order order = orderService.createOrder(TEST_USER);

        // 其他用户尝试取消
        assertThrows(ECommerceException.class, () -> {
            orderService.cancelOrder("otheruser", order.getOrderId());
        });
    }

    @Test
    @DisplayName("测试订单快照功能")
    void testOrderSnapshot() throws ECommerceException {
        // 恢复库存
        Product phone = productService.getProduct("P001");
        phone.setStock(10);

        cartService.addToCart(TEST_USER, "P001", 2);
        com.ecommerce.model.Order order = orderService.createOrder(TEST_USER);

        // 修改商品价格（模拟价格变动）
        phone.setPrice(new java.math.BigDecimal("3999.00"));

        // 获取订单，验证价格保持原样
        com.ecommerce.model.Order retrievedOrder = orderService.getOrder(order.getOrderId());
        assertEquals(0, retrievedOrder.getItems().get(0).getUnitPrice()
                .compareTo(new java.math.BigDecimal("2999.00")));
    }
}
