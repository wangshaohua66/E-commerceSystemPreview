package com.ecommerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ShoppingCart implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String username;
    private List<CartItem> items;
    
    public ShoppingCart() {
        this.items = new ArrayList<>();
    }
    
    public ShoppingCart(String username) {
        this.username = username;
        this.items = new ArrayList<>();
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public List<CartItem> getItems() {
        return items;
    }
    
    public void setItems(List<CartItem> items) {
        this.items = items;
    }
    
    public CartItem findItemByProductId(String productId) {
        for (CartItem item : items) {
            if (item.getProductId().equals(productId)) {
                return item;
            }
        }
        return null;
    }
    
    public void addItem(CartItem newItem) {
        CartItem existing = findItemByProductId(newItem.getProductId());
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + newItem.getQuantity());
        } else {
            items.add(newItem);
        }
    }
    
    public void removeItem(String productId) {
        items.removeIf(item -> item.getProductId().equals(productId));
    }
    
    public void clear() {
        items.clear();
    }
    
    @JsonIgnore
    public boolean isEmpty() {
        return items.isEmpty();
    }
    
    @JsonIgnore
    public BigDecimal getTotalAmount() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }
    
    @Override
    public String toString() {
        return String.format("ShoppingCart{username='%s', items=%s, total=%.2f}", 
            username, items, getTotalAmount());
    }
}
