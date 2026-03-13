package com.ecommerce.dao;

import com.ecommerce.model.Order;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class OrderDao {
    private final DataPersistenceManager persistenceManager;
    
    public OrderDao(DataPersistenceManager persistenceManager) {
        this.persistenceManager = persistenceManager;
    }
    
    public Order findById(String orderId) {
        List<Order> orders = persistenceManager.getDataStore().getOrders();
        for (Order order : orders) {
            if (order.getOrderId().equals(orderId)) {
                return order;
            }
        }
        return null;
    }
    
    public List<Order> findByUsername(String username) {
        List<Order> orders = persistenceManager.getDataStore().getOrders();
        return orders.stream()
                .filter(order -> order.getUsername().equals(username))
                .collect(Collectors.toList());
    }
    
    public void save(Order order) {
        persistenceManager.acquireWriteLock();
        try {
            persistenceManager.getDataStore().getOrders().add(order);
        } finally {
            persistenceManager.releaseWriteLock();
        }
    }
    
    public void update(Order order) {
        persistenceManager.acquireWriteLock();
        try {
            List<Order> orders = persistenceManager.getDataStore().getOrders();
            for (int i = 0; i < orders.size(); i++) {
                if (orders.get(i).getOrderId().equals(order.getOrderId())) {
                    orders.set(i, order);
                    break;
                }
            }
        } finally {
            persistenceManager.releaseWriteLock();
        }
    }
}
