package com.ecommerce.service;

import com.ecommerce.dao.DataStore;
import com.ecommerce.exception.*;
import com.ecommerce.model.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 订单服务类
 */
public class OrderService {
    private final DataStore dataStore;
    private final ProductService productService;
    private final CartService cartService;
    
    public OrderService() {
        this.dataStore = DataStore.getInstance();
        this.productService = new ProductService();
        this.cartService = new CartService();
    }
    
    /**
     * 创建订单
     */
    public synchronized Order createOrder(String username) throws ECommerceException {
        // 检查购物车是否为空
        if (cartService.isCartEmpty(username)) {
            throw new CartEmptyException();
        }
        
        Cart cart = cartService.viewCart(username);
        List<CartItem> cartItems = cart.getItemList();
        
        // 检查所有商品库存
        List<String> stockErrors = new ArrayList<>();
        for (CartItem item : cartItems) {
            Product product = productService.getProduct(item.getProductId());
            if (product == null) {
                stockErrors.add("商品 '" + item.getProductName() + "' 已不存在");
            } else if (!product.hasEnoughStock(item.getQuantity())) {
                stockErrors.add(String.format("商品 '%s' 库存不足，当前库存: %d，需要: %d",
                        product.getName(), product.getStock(), item.getQuantity()));
            }
        }
        
        if (!stockErrors.isEmpty()) {
            throw new ECommerceException("库存不足:\n  " + String.join("\n  ", stockErrors));
        }
        
        // 扣减库存
        for (CartItem item : cartItems) {
            boolean success = productService.decreaseStock(item.getProductId(), item.getQuantity());
            if (!success) {
                // 回滚已扣减的库存
                rollbackStock(cartItems, item.getProductId());
                throw new ECommerceException("扣减库存失败，请重试");
            }
        }
        
        // 生成订单号
        String orderId = generateOrderId();
        
        // 创建订单项（快照）
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem(
                    cartItem.getProductId(),
                    cartItem.getProductName(),
                    cartItem.getUnitPrice(),
                    cartItem.getQuantity()
            );
            orderItems.add(orderItem);
        }
        
        // 计算总价
        BigDecimal totalPrice = cart.getTotalPrice();
        
        // 创建订单
        Order order = new Order(
                orderId,
                username,
                LocalDateTime.now(),
                Order.OrderStatus.PENDING_PAYMENT,
                totalPrice,
                orderItems
        );
        
        // 保存订单
        dataStore.getOrders().put(orderId, order);
        dataStore.getUserOrders()
                .computeIfAbsent(username, k -> new ArrayList<>())
                .add(orderId);
        dataStore.saveOrders();
        
        // 清空购物车
        cartService.clearCart(username);
        
        return order;
    }
    
    /**
     * 回滚库存（创建订单失败时使用）
     */
    private void rollbackStock(List<CartItem> items, String excludeProductId) {
        for (CartItem item : items) {
            if (!item.getProductId().equals(excludeProductId)) {
                productService.increaseStock(item.getProductId(), item.getQuantity());
            }
        }
    }
    
    /**
     * 取消订单
     */
    public synchronized void cancelOrder(String username, String orderId) throws ECommerceException {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new OrderNotFoundException(orderId);
        }
        
        // 检查订单是否属于当前用户
        if (!order.getUsername().equals(username)) {
            throw new ECommerceException("无权操作此订单");
        }
        
        // 检查订单状态
        if (!order.canCancel()) {
            throw new OrderCannotCancelException(orderId, order.getStatus().getDisplayName());
        }
        
        // 恢复库存
        for (OrderItem item : order.getItems()) {
            productService.increaseStock(item.getProductId(), item.getQuantity());
        }
        
        // 更新订单状态
        order.setStatus(Order.OrderStatus.CANCELLED);
        dataStore.saveOrders();
    }
    
    /**
     * 获取用户的所有订单
     */
    public List<Order> getUserOrders(String username) {
        List<String> orderIds = dataStore.getUserOrders().get(username);
        if (orderIds == null) {
            return new ArrayList<>();
        }
        
        List<Order> orders = new ArrayList<>();
        for (String orderId : orderIds) {
            Order order = dataStore.getOrders().get(orderId);
            if (order != null) {
                orders.add(order);
            }
        }
        return orders;
    }
    
    /**
     * 根据ID获取订单
     */
    public Order getOrder(String orderId) {
        return dataStore.getOrders().get(orderId);
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderId() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
