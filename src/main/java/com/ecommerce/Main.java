package com.ecommerce;

import com.ecommerce.model.*;
import com.ecommerce.service.*;
import java.util.Collection;
import java.util.List;

public class Main {
    private static UserService userService;
    private static ProductService productService;
    private static CartService cartService;
    private static OrderService orderService;

    public static void main(String[] args) {
        System.out.println("=== 简易电商系统启动 ===");
        System.out.println("步骤1: 启动程序，加载数据...");
        initServices();
        System.out.println("数据加载完成");
        System.out.println();

        try {
            System.out.println("=== 步骤2: 注册用户alice，密码123 ===");
            userService.register("alice", "123");
            System.out.println("注册成功！用户alice已创建");
            System.out.println();

            System.out.println("=== 步骤3: 用户alice登录 ===");
            userService.login("alice", "123");
            System.out.println("登录成功！当前用户: " + userService.getCurrentUser());
            System.out.println();

            System.out.println("=== 步骤4: 打印所有商品列表 ===");
            printAllProducts();
            System.out.println();

            System.out.println("=== 步骤5: 操作购物车 ===");
            System.out.println("a) 添加2个手机(P001)...");
            try {
                cartService.addToCart("P001", 2);
                System.out.println("添加成功！");
            } catch (Exception e) {
                System.out.println("添加失败: " + e.getMessage());
            }

            System.out.println("b) 添加5个耳机(P002)...");
            try {
                cartService.addToCart("P002", 5);
                System.out.println("添加成功！");
            } catch (Exception e) {
                System.out.println("添加失败: " + e.getMessage());
            }

            System.out.println("c) 添加1个充电器(P003)...");
            try {
                cartService.addToCart("P003", 1);
                System.out.println("添加成功！");
            } catch (Exception e) {
                System.out.println("添加失败: " + e.getMessage());
            }
            System.out.println();

            System.out.println("=== 步骤6: 打印当前购物车内容 ===");
            printCart();
            System.out.println();

            System.out.println("=== 步骤7: 修改购物车 ===");
            System.out.println("a) 把手机数量改为3...");
            try {
                cartService.updateQuantity("P001", 3);
                System.out.println("修改成功！");
            } catch (Exception e) {
                System.out.println("修改失败: " + e.getMessage());
            }

            System.out.println("b) 把耳机数量改为6...");
            try {
                cartService.updateQuantity("P002", 6);
                System.out.println("修改成功！");
            } catch (Exception e) {
                System.out.println("修改失败: " + e.getMessage());
            }
            System.out.println();

            System.out.println("=== 打印最终购物车 ===");
            printCart();
            System.out.println();

            System.out.println("=== 步骤8: 基于购物车下单 ===");
            Order order = orderService.createOrder();
            System.out.println("下单成功！订单信息:");
            System.out.println(order);
            System.out.println();
            System.out.println("扣减库存后的商品库存:");
            printAllProducts();
            System.out.println();

            System.out.println("=== 步骤9: 打印购物车（应该为空） ===");
            printCart();
            System.out.println();

            System.out.println("=== 步骤10: 打印当前用户订单列表 ===");
            printUserOrders();
            System.out.println();

            System.out.println("=== 步骤11: 取消订单 ===");
            String orderId = order.getOrderId();
            try {
                orderService.cancelOrder(orderId);
                System.out.println("订单取消成功！订单号: " + orderId);
            } catch (Exception e) {
                System.out.println("取消失败: " + e.getMessage());
            }
            System.out.println();

            System.out.println("=== 步骤12: 打印商品库存（应该恢复） ===");
            printAllProducts();
            System.out.println();

            System.out.println("=== 步骤13: 尝试再次下单（购物车为空） ===");
            try {
                orderService.createOrder();
                System.out.println("下单成功！");
            } catch (Exception e) {
                System.out.println("下单失败: " + e.getMessage());
            }
            System.out.println();

            System.out.println("=== 步骤14: 程序结束 ===");
            System.out.println("所有数据已自动保存到data目录下的JSON文件中");
            System.out.println();
            System.out.println("=== 第二次运行验证（注释掉上面的步骤，取消下面注释可验证持久化） ===");
            // verifyPersistence();

        } catch (Exception e) {
            System.out.println("系统错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void initServices() {
        userService = new UserService();
        productService = new ProductService();
        cartService = new CartService(userService, productService);
        orderService = new OrderService(userService, cartService, productService);
    }

    private static void printAllProducts() {
        Collection<Product> products = productService.getAllProducts();
        for (Product p : products) {
            System.out.println(p);
        }
    }

    private static void printCart() {
        Collection<CartItem> items = cartService.getCartItems();
        if (items.isEmpty()) {
            System.out.println("购物车为空");
            return;
        }
        double total = 0;
        for (CartItem item : items) {
            System.out.println(item);
            total += item.getSubtotal();
        }
        System.out.printf("购物车总价: %.2f%n", total);
    }

    private static void printUserOrders() {
        List<Order> orders = orderService.getUserOrders();
        if (orders.isEmpty()) {
            System.out.println("暂无订单");
            return;
        }
        for (Order o : orders) {
            System.out.println(o);
            System.out.println("------------------------");
        }
    }

    private static void verifyPersistence() {
        System.out.println("=== 验证数据持久化 ===");
        System.out.println("重新加载数据...");
        userService = new UserService();
        productService = new ProductService();
        cartService = new CartService(userService, productService);
        orderService = new OrderService(userService, cartService, productService);
        
        try {
            userService.login("alice", "123");
            System.out.println("用户alice存在，已登录");
        } catch (Exception e) {
            System.out.println("用户alice验证失败: " + e.getMessage());
        }
        System.out.println("商品库存:");
        printAllProducts();
        System.out.println("订单列表:");
        printUserOrders();
    }
}
