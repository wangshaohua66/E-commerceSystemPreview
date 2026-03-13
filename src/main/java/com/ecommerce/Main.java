package com.ecommerce;

import com.ecommerce.dao.*;
import com.ecommerce.exception.*;
import com.ecommerce.model.*;
import com.ecommerce.service.*;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("        简易电商系统启动");
        System.out.println("========================================\n");
        
        DataPersistenceManager persistenceManager = new DataPersistenceManager();
        
        try {
            System.out.println("【步骤1】启动程序，加载数据...");
            persistenceManager.loadData();
            System.out.println();
        } catch (DataPersistenceException e) {
            System.err.println("加载数据失败: " + e.getMessage());
            return;
        }
        
        UserDao userDao = new UserDao(persistenceManager);
        ProductDao productDao = new ProductDao(persistenceManager);
        CartDao cartDao = new CartDao(persistenceManager);
        OrderDao orderDao = new OrderDao(persistenceManager);
        
        UserService userService = new UserService(userDao, persistenceManager);
        ProductService productService = new ProductService(productDao);
        CartService cartService = new CartService(cartDao, productService, persistenceManager, userService);
        OrderService orderService = new OrderService(orderDao, cartDao, productService, persistenceManager, userService);
        
        try {
            System.out.println("【步骤2】注册用户 alice，密码 123...");
            userService.register("alice", "123");
            System.out.println("✓ 注册成功！用户: alice");
            System.out.println();
            
            System.out.println("【步骤3】用户 alice 登录...");
            userService.login("alice", "123");
            System.out.println("✓ 登录成功！当前用户: " + userService.getCurrentUser().getUsername());
            System.out.println();
            
            System.out.println("【步骤4】打印所有商品列表...");
            printAllProducts(productService);
            System.out.println();
            
            System.out.println("【步骤5】操作购物车...");
            System.out.println("  5.1 添加 2 个手机 (P001)...");
            try {
                cartService.addToCart("P001", 2);
                System.out.println("  ✓ 添加成功！");
            } catch (EcommerceException e) {
                System.out.println("  ✗ 添加失败: " + e.getMessage());
            }
            
            System.out.println("  5.2 添加 5 个耳机 (P002)...");
            try {
                cartService.addToCart("P002", 5);
                System.out.println("  ✓ 添加成功！");
            } catch (EcommerceException e) {
                System.out.println("  ✗ 添加失败: " + e.getMessage());
            }
            
            System.out.println("  5.3 添加 3 个充电器 (P003，库存只有2)...");
            try {
                cartService.addToCart("P003", 3);
                System.out.println("  ✓ 添加成功！");
            } catch (EcommerceException e) {
                System.out.println("  ✗ 添加失败: " + e.getMessage());
            }
            System.out.println();
            
            System.out.println("【步骤6】打印当前购物车内容...");
            printCart(cartService);
            System.out.println();
            
            System.out.println("【步骤7】修改购物车...");
            System.out.println("  7.1 把手机数量改为 3...");
            try {
                cartService.updateCartItemQuantity("P001", 3);
                System.out.println("  ✓ 修改成功！");
            } catch (EcommerceException e) {
                System.out.println("  ✗ 修改失败: " + e.getMessage());
            }
            
            System.out.println("  7.2 把耳机数量改为 6 (库存只有5)...");
            try {
                cartService.updateCartItemQuantity("P002", 6);
                System.out.println("  ✓ 修改成功！");
            } catch (EcommerceException e) {
                System.out.println("  ✗ 修改失败: " + e.getMessage());
            }
            
            System.out.println("  7.3 打印最终购物车...");
            printCart(cartService);
            System.out.println();
            
            System.out.println("【步骤8】基于购物车下单...");
            try {
                Order order = orderService.createOrder();
                System.out.println("  ✓ 下单成功！");
                System.out.println("  订单信息:");
                printOrderDetail(order);
                System.out.println();
                
                System.out.println("  扣减库存后的商品库存:");
                printAllProducts(productService);
                System.out.println();
            } catch (EcommerceException e) {
                System.out.println("  ✗ 下单失败: " + e.getMessage());
            }
            
            System.out.println("【步骤9】打印购物车（应该为空）...");
            ShoppingCart cart = cartService.getCart();
            if (cart.isEmpty()) {
                System.out.println("  购物车为空");
            } else {
                printCart(cartService);
            }
            System.out.println();
            
            System.out.println("【步骤10】打印当前用户的所有订单...");
            List<Order> orders = orderService.getUserOrders();
            for (Order order : orders) {
                printOrderSummary(order);
            }
            System.out.println();
            
            if (!orders.isEmpty()) {
                String orderId = orders.get(0).getOrderId();
                System.out.println("【步骤11】取消订单 " + orderId + "...");
                try {
                    orderService.cancelOrder(orderId);
                    System.out.println("  ✓ 取消成功！");
                } catch (EcommerceException e) {
                    System.out.println("  ✗ 取消失败: " + e.getMessage());
                }
                System.out.println();
                
                System.out.println("【步骤12】打印商品库存（应该恢复）...");
                printAllProducts(productService);
                System.out.println();
            }
            
            System.out.println("【步骤13】尝试再次下单（购物车为空）...");
            try {
                orderService.createOrder();
                System.out.println("  ✓ 下单成功！");
            } catch (EcommerceException e) {
                System.out.println("  ✗ 下单失败: " + e.getMessage());
            }
            System.out.println();
            
            System.out.println("【步骤14】程序结束，数据已自动保存。");
            System.out.println("========================================");
            System.out.println("        简易电商系统结束");
            System.out.println("========================================");
            
        } catch (EcommerceException e) {
            System.err.println("操作失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void printAllProducts(ProductService productService) {
        List<Product> products = productService.getAllProducts();
        System.out.println("  商品列表:");
        System.out.printf("  %-6s %-10s %-10s %-8s%n", "ID", "名称", "价格", "库存");
        System.out.println("  --------------------------------");
        for (Product product : products) {
            System.out.printf("  %-6s %-10s %-10.2f %-8d%n", 
                product.getId(), product.getName(), product.getPrice(), product.getStock());
        }
    }
    
    private static void printCart(CartService cartService) throws NotLoggedInException {
        ShoppingCart cart = cartService.getCart();
        if (cart.isEmpty()) {
            System.out.println("  购物车为空");
            return;
        }
        
        System.out.println("  购物车内容:");
        System.out.printf("  %-10s %-10s %-8s %-8s%n", "商品", "单价", "数量", "小计");
        System.out.println("  ----------------------------------------");
        for (CartItem item : cart.getItems()) {
            System.out.printf("  %-10s %-10.2f %-8d %-10.2f%n", 
                item.getProductName(), item.getPrice(), item.getQuantity(), item.getSubtotal());
        }
        System.out.println("  ----------------------------------------");
        System.out.printf("  总计: %.2f%n", cart.getTotalAmount());
    }
    
    private static void printOrderDetail(Order order) {
        System.out.println("    订单号: " + order.getOrderId());
        System.out.println("    状态: " + order.getStatus().getDescription());
        System.out.println("    总价: " + order.getTotalAmount());
        System.out.println("    下单时间: " + order.getCreateTime());
        System.out.println("    商品明细:");
        for (OrderItem item : order.getItems()) {
            System.out.printf("      - %s: %.2f × %d = %.2f%n", 
                item.getProductName(), item.getPrice(), item.getQuantity(), item.getSubtotal());
        }
    }
    
    private static void printOrderSummary(Order order) {
        System.out.printf("  订单号: %s, 状态: %s, 总价: %.2f, 时间: %s%n",
            order.getOrderId(), order.getStatus().getDescription(), 
            order.getTotalAmount(), order.getCreateTime());
    }
}
