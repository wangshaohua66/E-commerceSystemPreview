package com.ecommerce.dao;

import com.ecommerce.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProductDao {
    private final DataPersistenceManager persistenceManager;
    
    public ProductDao(DataPersistenceManager persistenceManager) {
        this.persistenceManager = persistenceManager;
    }
    
    public Product findById(String id) {
        Map<String, Product> products = persistenceManager.getDataStore().getProducts();
        return products.get(id);
    }
    
    public List<Product> findAll() {
        Map<String, Product> products = persistenceManager.getDataStore().getProducts();
        return new ArrayList<>(products.values());
    }
    
    public void update(Product product) {
        persistenceManager.acquireWriteLock();
        try {
            persistenceManager.getDataStore().getProducts().put(product.getId(), product);
        } finally {
            persistenceManager.releaseWriteLock();
        }
    }
}
