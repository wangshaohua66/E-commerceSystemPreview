package com.ecommerce.dao;

import com.ecommerce.model.CartItem;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CartDAO {
    private Map<String, Map<String, CartItem>> userCarts;
    private static CartDAO instance;

    private CartDAO() {
        userCarts = new ConcurrentHashMap<>();
        load();
    }

    public static synchronized CartDAO getInstance() {
        if (instance == null) {
            instance = new CartDAO();
        }
        return instance;
    }

    public Collection<CartItem> getCartItems(String username) {
        Map<String, CartItem> cart = userCarts.get(username);
        if (cart == null) {
            cart = new ConcurrentHashMap<>();
            userCarts.put(username, cart);
        }
        return cart.values();
    }

    public Map<String, CartItem> getCartMap(String username) {
        Map<String, CartItem> cart = userCarts.get(username);
        if (cart == null) {
            cart = new ConcurrentHashMap<>();
            userCarts.put(username, cart);
        }
        return cart;
    }

    public void addToCart(String username, CartItem item) throws IOException {
        Map<String, CartItem> cart = getCartMap(username);
        CartItem existing = cart.get(item.getProductId());
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + item.getQuantity());
        } else {
            cart.put(item.getProductId(), item);
        }
        save();
    }

    public void updateCartItem(String username, CartItem item) throws IOException {
        Map<String, CartItem> cart = getCartMap(username);
        if (item.getQuantity() <= 0) {
            cart.remove(item.getProductId());
        } else {
            cart.put(item.getProductId(), item);
        }
        save();
    }

    public void removeFromCart(String username, String productId) throws IOException {
        Map<String, CartItem> cart = getCartMap(username);
        cart.remove(productId);
        save();
    }

    public void clearCart(String username) throws IOException {
        Map<String, CartItem> cart = userCarts.get(username);
        if (cart != null) {
            cart.clear();
        }
        save();
    }

    private void load() {
        try {
            Map<String, Map<String, CartItem>> loaded = FileStorage.loadCarts();
            if (loaded != null) {
                userCarts = new ConcurrentHashMap<>();
                for (Map.Entry<String, Map<String, CartItem>> entry : loaded.entrySet()) {
                    userCarts.put(entry.getKey(), new ConcurrentHashMap<>(entry.getValue()));
                }
            }
        } catch (IOException e) {
            System.out.println("加载购物车数据失败: " + e.getMessage());
        }
    }

    private void save() throws IOException {
        FileStorage.saveCarts(userCarts);
    }
}
