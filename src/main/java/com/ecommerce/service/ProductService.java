package com.ecommerce.service;

import com.ecommerce.dao.ProductDAO;
import com.ecommerce.model.Product;
import java.io.IOException;
import java.util.Collection;

public class ProductService {
    private ProductDAO productDAO;

    public ProductService() {
        this.productDAO = ProductDAO.getInstance();
    }

    public Collection<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    public Product getProduct(String productId) {
        return productDAO.getProduct(productId);
    }

    public Product requireProductExists(String productId) throws IllegalArgumentException {
        Product product = productDAO.getProduct(productId);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在: " + productId);
        }
        return product;
    }

    public void checkStock(String productId, int quantity) throws IllegalArgumentException {
        Product product = requireProductExists(productId);
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException(String.format(
                "商品[%s]库存不足，当前库存: %d，需要: %d", 
                product.getName(), product.getStock(), quantity));
        }
    }

    public void deductStock(String productId, int quantity) throws IOException, IllegalArgumentException {
        Product product = requireProductExists(productId);
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException(String.format(
                "商品[%s]库存不足，当前库存: %d，需要扣减: %d", 
                product.getName(), product.getStock(), quantity));
        }
        product.setStock(product.getStock() - quantity);
        productDAO.updateProduct(product);
    }

    public void restoreStock(String productId, int quantity) throws IOException {
        Product product = requireProductExists(productId);
        product.setStock(product.getStock() + quantity);
        productDAO.updateProduct(product);
    }
}
