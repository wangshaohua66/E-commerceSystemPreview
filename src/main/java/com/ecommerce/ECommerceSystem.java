package com.ecommerce;

import com.ecommerce.dao.DataStore;
import com.ecommerce.exception.ECommerceException;
import com.ecommerce.model.*;
import com.ecommerce.service.*;

import java.util.List;

public class ECommerceSystem {
    
    private final UserService userService;
    private final ProductService productService;
    private final CartService cartService;
    private final OrderService orderService;
    
    public ECommerceSystem() {
        this.userService = new UserService();
        this.productService = new ProductService();
        this.cartService = new CartService();
        this.orderService = new OrderService();
    }
    
    public static void main(String[] args) {
        ECommerceSystem system = new ECommerceSystem();
        system.runDemo();
    }
    
    public void runDemo() {
        printSeparator();
        System.out.println("欢迎使用简易电商系统");
        printSeparator();
        
        initializeData();
        registerUser("alice", "123");
        loginUser("alice", "123");
        showProducts();
        operateCart();
        showCart();
        modifyCart();
        Order order = placeOrder();
        showCart();
        showOrders();
        cancelOrder(order.getOrderId());
        showProducts();
        tryPlaceOrderWithEmptyCart();
        
        printSeparator();
        System.out.println("演示结束，数据已保存到 data 目录");
        printSeparator();
    }
    
    private void initializeData() {
        System.out.println("\n【步骤1】启动程序，加载数据...");
        DataStore.getInstance().initialize();
        System.out.println("数据加载完成");
    }
    
    private void registerUser(String username, String password) {
        System.out.println("\n【步骤2】注册用户 '" + username + "'...");
        try {
            userService.register(username, password);
            System.out.println("注册成功！用户名: " + username);
        } catch (ECommerceException e) {
            System.out.println("注册失败: " + e.getMessage());
        }
    }
    
    private void loginUser(String username, String password) {
        System.out.println("\n【步骤3】用户登录 '" + username + "'...");
        try {
            userService.login(username, password);
            System.out.println("登录成功！当前用户: " + username);
        } catch (ECommerceException e) {
            System.out.println("登录失败: " + e.getMessage());
        }
    }
    
    private void showProducts() {
        System.out.println("\n【步骤4】商品列表：");
        System.out.println("----------------------------------------");
        System.out.printf("%-8s %-10s %-10s %-8s%n", "ID", "名称", "价格", "库存");
        System.out.println("----------------------------------------");
        
        List<Product> products = productService.getAllProducts();
        for (Product p : products) {
            System.out.printf("%-8s %-10s ¥%-9.2f %-8d%n", 
                    p.getId(), p.getName(), p.getPrice(), p.getStock());
        }
        System.out.println("----------------------------------------");
    }
    
    private void operateCart() {
        System.out.println("\n【步骤5】操作购物车：");
        
        System.out.println("  添加 2 个手机...");
        try {
            cartService.addToCart(userService.getCurrentUser(), "P001", 2);
            System.out.println("  成功：已添加 2 个手机到购物车");
        } catch (ECommerceException e) {
            System.out.println("  失败: " + e.getMessage());
        }
        
        System.out.println("  添加 5 个耳机...");
        try {
            cartService.addToCart(userService.getCurrentUser(), "P002", 5);
            System.out.println("  成功：已添加 5 个耳机到购物车");
        } catch (ECommerceException e) {
            System.out.println("  失败: " + e.getMessage());
        }
        
        System.out.println("  添加 10 个充电器（库存不足测试）...");
        try {
            cartService.addToCart(userService.getCurrentUser(), "P003", 10);
            System.out.println("  成功：已添加 10 个充电器到购物车");
        } catch (ECommerceException e) {
            System.out.println("  失败: " + e.getMessage());
        }
    }
    
    private void showCart() {
        System.out.println("\n【步骤6】当前购物车内容：");
        Cart cart = cartService.viewCart(userService.getCurrentUser());
        
        if (cart.isEmpty()) {
            System.out.println("  购物车为空");
            return;
        }
        
        System.out.println("----------------------------------------");
        System.out.printf("%-10s %-8s %-10s %-10s%n", "商品名称", "数量", "单价", "小计");
        System.out.println("----------------------------------------");
        
        for (CartItem item : cart.getItemList()) {
            System.out.printf("%-10s %-8d ¥%-9.2f ¥%-9.2f%n",
                    item.getProductName(), item.getQuantity(), 
                    item.getUnitPrice(), item.getSubtotal());
        }
        System.out.println("----------------------------------------");
        System.out.printf("总计: ¥%.2f%n", cart.getTotalPrice());
    }
    
    private void modifyCart() {
        System.out.println("\n【步骤7】修改购物车：");
        String username = userService.getCurrentUser();
        
        System.out.println("  把手机数量改为 3...");
        try {
            cartService.updateQuantity(username, "P001", 3);
            System.out.println("  成功：手机数量已改为 3");
        } catch (ECommerceException e) {
            System.out.println("  失败: " + e.getMessage());
        }
        
        System.out.println("  把耳机数量改为 6（库存不足测试）...");
        try {
            cartService.updateQuantity(username, "P002", 6);
            System.out.println("  成功：耳机数量已改为 6");
        } catch (ECommerceException e) {
            System.out.println("  失败: " + e.getMessage());
        }
        
        System.out.println("  移除充电器（如果存在）...");
        try {
            cartService.removeFromCart(username, "P003");
            System.out.println("  成功：已移除充电器");
        } catch (ECommerceException e) {
            System.out.println("  提示: " + e.getMessage());
        }
        
        System.out.println("\n  最终购物车内容：");
        Cart cart = cartService.viewCart(username);
        System.out.println("----------------------------------------");
        System.out.printf("%-10s %-8s %-10s %-10s%n", "商品名称", "数量", "单价", "小计");
        System.out.println("----------------------------------------");
        for (CartItem item : cart.getItemList()) {
            System.out.printf("%-10s %-8d ¥%-9.2f ¥%-9.2f%n",
                    item.getProductName(), item.getQuantity(), 
                    item.getUnitPrice(), item.getSubtotal());
        }
        System.out.println("----------------------------------------");
        System.out.printf("总计: ¥%.2f%n", cart.getTotalPrice());
    }
    
    private Order placeOrder() {
        System.out.println("\n【步骤8】基于购物车下单...");
        try {
            Order order = orderService.createOrder(userService.getCurrentUser());
            
            System.out.println("下单成功！");
            System.out.println("----------------------------------------");
            System.out.println("订单号: " + order.getOrderId());
            System.out.println("状态: " + order.getStatus().getDisplayName());
            System.out.println("下单时间: " + order.getOrderTime());
            System.out.println("总价: ¥" + order.getTotalPrice());
            System.out.println("商品明细：");
            for (OrderItem item : order.getItems()) {
                System.out.printf("  - %s x%d, 单价: ¥%.2f, 小计: ¥%.2f%n",
                        item.getProductName(), item.getQuantity(),
                        item.getUnitPrice(), item.getSubtotal());
            }
            System.out.println("----------------------------------------");
            
            System.out.println("\n扣减库存后的商品库存：");
            showProducts();
            
            return order;
        } catch (ECommerceException e) {
            System.out.println("下单失败: " + e.getMessage());
            return null;
        }
    }
    
    private void showOrders() {
        System.out.println("\n【步骤10】当前用户的所有订单：");
        List<Order> orders = orderService.getUserOrders(userService.getCurrentUser());
        
        if (orders.isEmpty()) {
            System.out.println("  暂无订单");
            return;
        }
        
        for (Order order : orders) {
            System.out.println("----------------------------------------");
            System.out.println("订单号: " + order.getOrderId());
            System.out.println("状态: " + order.getStatus().getDisplayName());
            System.out.println("下单时间: " + order.getOrderTime());
            System.out.println("总价: ¥" + order.getTotalPrice());
            System.out.println("商品明细：");
            for (OrderItem item : order.getItems()) {
                System.out.printf("  - %s x%d, 单价: ¥%.2f, 小计: ¥%.2f%n",
                        item.getProductName(), item.getQuantity(),
                        item.getUnitPrice(), item.getSubtotal());
            }
        }
        System.out.println("----------------------------------------");
    }
    
    private void cancelOrder(String orderId) {
        System.out.println("\n【步骤11】取消订单 '" + orderId + "'...");
        try {
            orderService.cancelOrder(userService.getCurrentUser(), orderId);
            System.out.println("取消成功！订单状态已更新为'已取消'");
            System.out.println("商品库存已恢复");
        } catch (ECommerceException e) {
            System.out.println("取消失败: " + e.getMessage());
        }
    }
    
    private void tryPlaceOrderWithEmptyCart() {
        System.out.println("\n【步骤13】尝试再次下单（购物车为空）...");
        try {
            orderService.createOrder(userService.getCurrentUser());
            System.out.println("下单成功");
        } catch (ECommerceException e) {
            System.out.println("下单失败: " + e.getMessage());
        }
    }
    
    private void printSeparator() {
        System.out.println("========================================");
    }
}
