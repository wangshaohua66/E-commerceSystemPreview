package com.ecommerce.service;

import com.ecommerce.dao.ProductDao;
import com.ecommerce.exception.ProductNotFoundException;
import com.ecommerce.model.Product;

import java.util.List;

public class ProductService {
    private final ProductDao productDao;
    
    public ProductService(ProductDao productDao) {
        this.productDao = productDao;
    }
    
    public List<Product> getAllProducts() {
        return productDao.findAll();
    }
    
    public Product getProductById(String id) throws ProductNotFoundException {
        Product product = productDao.findById(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        return product;
    }
    
    public void updateStock(String productId, int quantity) throws ProductNotFoundException {
        Product product = getProductById(productId);
        product.setStock(product.getStock() + quantity);
        productDao.update(product);
    }
    
    public boolean checkStock(String productId, int requiredQuantity) throws ProductNotFoundException {
        Product product = getProductById(productId);
        return product.getStock() >= requiredQuantity;
    }
    
    public int getStock(String productId) throws ProductNotFoundException {
        return getProductById(productId).getStock();
    }
}
