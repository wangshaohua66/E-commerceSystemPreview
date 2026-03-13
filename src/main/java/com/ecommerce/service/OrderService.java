package com.ecommerce.service;

import com.ecommerce.dao.OrderDAO;
import com.ecommerce.model.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderService {
    private OrderDAO orderDAO;
    private UserService userService;
    private CartService cartService;
    private ProductService productService;

    public OrderService(UserService userService, CartService cartService, ProductService productService) {
        this.orderDAO = OrderDAO.getInstance();
        this.userService = userService;
        this.cartService = cartService;
        this.productService = productService;
    }

    public Order createOrder() throws IllegalArgumentException, IOException {
        userService.requireLogin();
        
        if (cartService.isCartEmpty()) {
            throw new IllegalArgumentException("购物车为空，不能下单");
        }
        
        String username = userService.getCurrentUser();
        List<CartItem> cartItems = new ArrayList<>(cartService.getCartItems());
        
        for (CartItem item : cartItems) {
            productService.checkStock(item.getProductId(), item.getQuantity());
        }
        
        String orderId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0;
        
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem(
                cartItem.getProductId(),
                cartItem.getProductName(),
                cartItem.getPrice(),
                cartItem.getQuantity()
            );
            orderItems.add(orderItem);
            totalAmount += cartItem.getSubtotal();
        }
        
        Order order = new Order(
            orderId,
            username,
            LocalDateTime.now(),
            Order.OrderStatus.PENDING_PAYMENT,
            totalAmount,
            orderItems
        );
        
        for (CartItem item : cartItems) {
            productService.deductStock(item.getProductId(), item.getQuantity());
        }
        
        cartService.clearCart();
        orderDAO.addOrder(username, order);
        
        return order;
    }

    public List<Order> getUserOrders() {
        userService.requireLogin();
        return orderDAO.getUserOrders(userService.getCurrentUser());
    }

    public void cancelOrder(String orderId) throws IllegalArgumentException, IOException {
        userService.requireLogin();
        String username = userService.getCurrentUser();
        Order order = orderDAO.getOrder(username, orderId);
        
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (order.getStatus() != Order.OrderStatus.PENDING_PAYMENT) {
            throw new IllegalArgumentException("订单状态不是待支付，不能取消");
        }
        
        order.setStatus(Order.OrderStatus.CANCELLED);
        
        for (OrderItem item : order.getItems()) {
            productService.restoreStock(item.getProductId(), item.getQuantity());
        }
        
        orderDAO.updateOrder(username, order);
    }
}
