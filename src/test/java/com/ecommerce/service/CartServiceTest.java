package com.ecommerce.service;

import com.ecommerce.dao.*;
import com.ecommerce.exception.*;
import com.ecommerce.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("购物车服务测试")
class CartServiceTest {
    
    private CartService cartService;
    private UserService userService;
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
        
        userService = new UserService(userDao, persistenceManager);
        ProductService productService = new ProductService(productDao);
        cartService = new CartService(cartDao, productService, persistenceManager, userService);
        
        userService.register("testuser", "password");
        userService.login("testuser", "password");
    }
    
    @Test
    @DisplayName("测试添加商品到购物车-成功")
    void testAddToCartSuccess() throws Exception {
        cartService.addToCart("P001", 2);
        
        ShoppingCart cart = cartService.getCart();
        assertFalse(cart.isEmpty());
        assertEquals(1, cart.getItems().size());
        
        CartItem item = cart.findItemByProductId("P001");
        assertNotNull(item);
        assertEquals(2, item.getQuantity());
    }
    
    @Test
    @DisplayName("测试添加商品到购物车-库存不足")
    void testAddToCartInsufficientStock() {
        assertThrows(InsufficientStockException.class, () -> 
            cartService.addToCart("P001", 20));
    }
    
    @Test
    @DisplayName("测试添加商品到购物车-累加数量")
    void testAddToCartAccumulate() throws Exception {
        cartService.addToCart("P001", 2);
        cartService.addToCart("P001", 3);
        
        ShoppingCart cart = cartService.getCart();
        CartItem item = cart.findItemByProductId("P001");
        assertEquals(5, item.getQuantity());
    }
    
    @Test
    @DisplayName("测试添加商品到购物车-累加后库存不足")
    void testAddToCartAccumulateInsufficientStock() throws Exception {
        cartService.addToCart("P001", 8);
        assertThrows(InsufficientStockException.class, () -> 
            cartService.addToCart("P001", 5));
    }
    
    @Test
    @DisplayName("测试添加商品到购物车-商品不存在")
    void testAddToCartProductNotFound() {
        assertThrows(ProductNotFoundException.class, () -> 
            cartService.addToCart("P999", 1));
    }
    
    @Test
    @DisplayName("测试未登录添加商品")
    void testAddToCartNotLoggedIn() {
        userService.logout();
        assertThrows(NotLoggedInException.class, () -> 
            cartService.addToCart("P001", 1));
    }
    
    @Test
    @DisplayName("测试修改购物车商品数量-成功")
    void testUpdateCartItemQuantitySuccess() throws Exception {
        cartService.addToCart("P001", 2);
        cartService.updateCartItemQuantity("P001", 5);
        
        ShoppingCart cart = cartService.getCart();
        CartItem item = cart.findItemByProductId("P001");
        assertEquals(5, item.getQuantity());
    }
    
    @Test
    @DisplayName("测试修改购物车商品数量-设为0移除")
    void testUpdateCartItemQuantityRemove() throws Exception {
        cartService.addToCart("P001", 2);
        cartService.updateCartItemQuantity("P001", 0);
        
        ShoppingCart cart = cartService.getCart();
        assertTrue(cart.isEmpty());
    }
    
    @Test
    @DisplayName("测试修改购物车商品数量-库存不足")
    void testUpdateCartItemQuantityInsufficientStock() throws Exception {
        cartService.addToCart("P001", 2);
        assertThrows(InsufficientStockException.class, () -> 
            cartService.updateCartItemQuantity("P001", 20));
    }
    
    @Test
    @DisplayName("测试修改购物车商品数量-商品不在购物车")
    void testUpdateCartItemQuantityNotInCart() {
        assertThrows(CartItemNotFoundException.class, () -> 
            cartService.updateCartItemQuantity("P001", 5));
    }
    
    @Test
    @DisplayName("测试移除购物车商品")
    void testRemoveFromCart() throws Exception {
        cartService.addToCart("P001", 2);
        cartService.removeFromCart("P001");
        
        ShoppingCart cart = cartService.getCart();
        assertTrue(cart.isEmpty());
    }
    
    @Test
    @DisplayName("测试移除购物车商品-商品不在购物车")
    void testRemoveFromCartNotInCart() {
        assertThrows(CartItemNotFoundException.class, () -> 
            cartService.removeFromCart("P001"));
    }
    
    @Test
    @DisplayName("测试清空购物车")
    void testClearCart() throws Exception {
        cartService.addToCart("P001", 2);
        cartService.addToCart("P002", 3);
        
        cartService.clearCart();
        
        ShoppingCart cart = cartService.getCart();
        assertTrue(cart.isEmpty());
    }
    
    @Test
    @DisplayName("测试购物车总价计算")
    void testCartTotalAmount() throws Exception {
        cartService.addToCart("P001", 2);
        cartService.addToCart("P002", 3);
        
        ShoppingCart cart = cartService.getCart();
        assertEquals(0, cart.getTotalAmount().compareTo(new java.math.BigDecimal("6895.00")));
    }
}
