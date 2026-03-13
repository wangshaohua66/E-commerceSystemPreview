package com.ecommerce.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Map<String, User> users;
    private Map<String, Product> products;
    private Map<String, ShoppingCart> carts;
    private List<Order> orders;
    
    public DataStore() {
        this.users = new ConcurrentHashMap<>();
        this.products = new ConcurrentHashMap<>();
        this.carts = new ConcurrentHashMap<>();
        this.orders = new ArrayList<>();
    }
    
    public Map<String, User> getUsers() {
        return users;
    }
    
    public void setUsers(Map<String, User> users) {
        this.users = users;
    }
    
    public Map<String, Product> getProducts() {
        return products;
    }
    
    public void setProducts(Map<String, Product> products) {
        this.products = products;
    }
    
    public Map<String, ShoppingCart> getCarts() {
        return carts;
    }
    
    public void setCarts(Map<String, ShoppingCart> carts) {
        this.carts = carts;
    }
    
    public List<Order> getOrders() {
        return orders;
    }
    
    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
}
