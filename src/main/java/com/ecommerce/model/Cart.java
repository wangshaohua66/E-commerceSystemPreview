package com.ecommerce.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 购物车实体类
 */
public class Cart implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String username;
    private Map<String, CartItem> items;
    
    public Cart() {
        this.items = new HashMap<>();
    }
    
    public Cart(String username) {
        this.username = username;
        this.items = new HashMap<>();
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public Map<String, CartItem> getItems() {
        return items;
    }
    
    public void setItems(Map<String, CartItem> items) {
        this.items = items;
    }
    
    /**
     * 添加商品到购物车
     */
    public void addItem(CartItem item) {
        String productId = item.getProductId();
        if (items.containsKey(productId)) {
            CartItem existingItem = items.get(productId);
            existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
        } else {
            items.put(productId, item);
        }
    }
    
    /**
     * 修改商品数量
     */
    public boolean updateQuantity(String productId, int newQuantity) {
        if (newQuantity <= 0) {
            items.remove(productId);
            return true;
        }
        
        CartItem item = items.get(productId);
        if (item != null) {
            item.setQuantity(newQuantity);
            return true;
        }
        return false;
    }
    
    /**
     * 移除商品
     */
    public boolean removeItem(String productId) {
        return items.remove(productId) != null;
    }
    
    /**
     * 清空购物车
     */
    public void clear() {
        items.clear();
    }
    
    /**
     * 是否为空
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }
    
    /**
     * 获取购物车商品列表
     */
    public List<CartItem> getItemList() {
        return new ArrayList<>(items.values());
    }
    
    /**
     * 获取购物车总价
     */
    public BigDecimal getTotalPrice() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    /**
     * 获取指定商品的数量
     */
    public int getQuantity(String productId) {
        CartItem item = items.get(productId);
        return item != null ? item.getQuantity() : 0;
    }
    
    @Override
    public String toString() {
        return String.format("Cart{username='%s', items=%d, totalPrice=%.2f}",
                username, items.size(), getTotalPrice());
    }
}
