package com.ecommerce.dao;

import com.ecommerce.model.Order;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OrderDAO {
    private Map<String, List<Order>> userOrders;
    private static OrderDAO instance;

    private OrderDAO() {
        userOrders = new ConcurrentHashMap<>();
        load();
    }

    public static synchronized OrderDAO getInstance() {
        if (instance == null) {
            instance = new OrderDAO();
        }
        return instance;
    }

    public List<Order> getUserOrders(String username) {
        List<Order> orders = userOrders.get(username);
        if (orders == null) {
            orders = new ArrayList<>();
            userOrders.put(username, orders);
        }
        return new ArrayList<>(orders);
    }

    public void addOrder(String username, Order order) throws IOException {
        List<Order> orders = userOrders.get(username);
        if (orders == null) {
            orders = new ArrayList<>();
            userOrders.put(username, orders);
        }
        orders.add(order);
        save();
    }

    public Order getOrder(String username, String orderId) {
        List<Order> orders = userOrders.get(username);
        if (orders != null) {
            for (Order order : orders) {
                if (order.getOrderId().equals(orderId)) {
                    return order;
                }
            }
        }
        return null;
    }

    public void updateOrder(String username, Order order) throws IOException {
        List<Order> orders = userOrders.get(username);
        if (orders != null) {
            for (int i = 0; i < orders.size(); i++) {
                if (orders.get(i).getOrderId().equals(order.getOrderId())) {
                    orders.set(i, order);
                    save();
                    return;
                }
            }
        }
    }

    private void load() {
        try {
            Map<String, List<Order>> loaded = FileStorage.loadOrders();
            if (loaded != null) {
                userOrders = new ConcurrentHashMap<>(loaded);
            }
        } catch (IOException e) {
            System.out.println("加载订单数据失败: " + e.getMessage());
        }
    }

    private void save() throws IOException {
        FileStorage.saveOrders(userOrders);
    }
}
