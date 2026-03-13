package com.ecommerce.service;

import com.ecommerce.dao.DataStore;
import com.ecommerce.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 商品服务类
 */
public class ProductService {
    private final DataStore dataStore;
    
    public ProductService() {
        this.dataStore = DataStore.getInstance();
    }
    
    /**
     * 获取所有商品
     */
    public List<Product> getAllProducts() {
        return new ArrayList<>(dataStore.getProducts().values());
    }
    
    /**
     * 根据ID获取商品
     */
    public Product getProduct(String productId) {
        return dataStore.getProducts().get(productId);
    }
    
    /**
     * 检查商品库存是否足够
     */
    public boolean checkStock(String productId, int quantity) {
        Product product = getProduct(productId);
        if (product == null) {
            return false;
        }
        return product.hasEnoughStock(quantity);
    }
    
    /**
     * 获取商品当前库存
     */
    public int getStock(String productId) {
        Product product = getProduct(productId);
        return product != null ? product.getStock() : 0;
    }
    
    /**
     * 减少商品库存（下单时使用）
     */
    public synchronized boolean decreaseStock(String productId, int quantity) {
        Product product = dataStore.getProducts().get(productId);
        if (product == null) {
            return false;
        }
        boolean success = product.decreaseStock(quantity);
        if (success) {
            dataStore.saveProducts();
        }
        return success;
    }
    
    /**
     * 增加商品库存（取消订单时使用）
     */
    public synchronized void increaseStock(String productId, int quantity) {
        Product product = dataStore.getProducts().get(productId);
        if (product != null) {
            product.increaseStock(quantity);
            dataStore.saveProducts();
        }
    }
}
