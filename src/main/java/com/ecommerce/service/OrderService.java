package com.ecommerce.service;

import com.ecommerce.dao.CartDao;
import com.ecommerce.dao.DataPersistenceManager;
import com.ecommerce.dao.OrderDao;
import com.ecommerce.dao.ProductDao;
import com.ecommerce.exception.*;
import com.ecommerce.model.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final OrderDao orderDao;
    private final CartDao cartDao;
    private final ProductService productService;
    private final DataPersistenceManager persistenceManager;
    private final UserService userService;
    
    public OrderService(OrderDao orderDao, CartDao cartDao, ProductService productService,
                        DataPersistenceManager persistenceManager, UserService userService) {
        this.orderDao = orderDao;
        this.cartDao = cartDao;
        this.productService = productService;
        this.persistenceManager = persistenceManager;
        this.userService = userService;
    }
    
    private void checkLogin() throws NotLoggedInException {
        if (!userService.isLoggedIn()) {
            throw new NotLoggedInException();
        }
    }
    
    public Order createOrder() throws NotLoggedInException, EmptyCartException, 
            ProductNotFoundException, InsufficientStockException {
        checkLogin();
        
        String username = userService.getCurrentUser().getUsername();
        ShoppingCart cart = cartDao.findByUsername(username);
        
        if (cart == null || cart.isEmpty()) {
            throw new EmptyCartException();
        }
        
        for (CartItem cartItem : cart.getItems()) {
            Product product = productService.getProductById(cartItem.getProductId());
            if (product.getStock() < cartItem.getQuantity()) {
                throw new InsufficientStockException(product.getName(), product.getStock(), cartItem.getQuantity());
            }
        }
        
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem(
                cartItem.getProductId(),
                cartItem.getProductName(),
                cartItem.getPrice(),
                cartItem.getQuantity()
            );
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(cartItem.getSubtotal());
            
            Product product = productService.getProductById(cartItem.getProductId());
            product.setStock(product.getStock() - cartItem.getQuantity());
            productService.updateStock(cartItem.getProductId(), -cartItem.getQuantity());
        }
        
        Order order = new Order(username, orderItems, totalAmount);
        orderDao.save(order);
        
        cart.clear();
        cartDao.save(cart);
        
        try {
            persistenceManager.saveData();
        } catch (Exception e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
        
        return order;
    }
    
    public List<Order> getUserOrders() throws NotLoggedInException {
        checkLogin();
        
        String username = userService.getCurrentUser().getUsername();
        return orderDao.findByUsername(username);
    }
    
    public Order getOrderByOrderId(String orderId) throws NotLoggedInException, OrderNotFoundException {
        checkLogin();
        
        Order order = orderDao.findById(orderId);
        if (order == null) {
            throw new OrderNotFoundException(orderId);
        }
        
        if (!order.getUsername().equals(userService.getCurrentUser().getUsername())) {
            throw new OrderNotFoundException(orderId);
        }
        
        return order;
    }
    
    public void cancelOrder(String orderId) throws NotLoggedInException, OrderNotFoundException, 
            OrderCannotBeCancelledException, ProductNotFoundException {
        checkLogin();
        
        Order order = getOrderByOrderId(orderId);
        
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new OrderCannotBeCancelledException(orderId, order.getStatus().getDescription());
        }
        
        for (OrderItem orderItem : order.getItems()) {
            Product product = productService.getProductById(orderItem.getProductId());
            product.setStock(product.getStock() + orderItem.getQuantity());
            productService.updateStock(orderItem.getProductId(), orderItem.getQuantity());
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        orderDao.update(order);
        
        try {
            persistenceManager.saveData();
        } catch (Exception e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
    }
}
