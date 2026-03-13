package com.ecommerce.dao;

import com.ecommerce.model.ShoppingCart;

import java.util.Map;

public class CartDao {
    private final DataPersistenceManager persistenceManager;
    
    public CartDao(DataPersistenceManager persistenceManager) {
        this.persistenceManager = persistenceManager;
    }
    
    public ShoppingCart findByUsername(String username) {
        Map<String, ShoppingCart> carts = persistenceManager.getDataStore().getCarts();
        return carts.get(username);
    }
    
    public ShoppingCart getOrCreateCart(String username) {
        Map<String, ShoppingCart> carts = persistenceManager.getDataStore().getCarts();
        return carts.computeIfAbsent(username, ShoppingCart::new);
    }
    
    public void save(ShoppingCart cart) {
        persistenceManager.acquireWriteLock();
        try {
            persistenceManager.getDataStore().getCarts().put(cart.getUsername(), cart);
        } finally {
            persistenceManager.releaseWriteLock();
        }
    }
    
    public void delete(String username) {
        persistenceManager.acquireWriteLock();
        try {
            persistenceManager.getDataStore().getCarts().remove(username);
        } finally {
            persistenceManager.releaseWriteLock();
        }
    }
}
