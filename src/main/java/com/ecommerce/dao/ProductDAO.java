package com.ecommerce.dao;

import com.ecommerce.model.Product;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ProductDAO {
    private Map<String, Product> products;
    private static ProductDAO instance;

    private ProductDAO() {
        products = new ConcurrentHashMap<>();
        load();
        if (products.isEmpty()) {
            initDefaultProducts();
        }
    }

    public static synchronized ProductDAO getInstance() {
        if (instance == null) {
            instance = new ProductDAO();
        }
        return instance;
    }

    private void initDefaultProducts() {
        try {
            addProduct(new Product("P001", "手机", 2999.00, 10));
            addProduct(new Product("P002", "耳机", 299.00, 5));
            addProduct(new Product("P003", "充电器", 59.00, 0));
            System.out.println("已初始化默认商品数据");
        } catch (IOException e) {
            System.out.println("初始化默认商品失败: " + e.getMessage());
        }
    }

    public Collection<Product> getAllProducts() {
        return products.values();
    }

    public Product getProduct(String productId) {
        return products.get(productId);
    }

    public void addProduct(Product product) throws IOException {
        products.put(product.getProductId(), product);
        save();
    }

    public void updateProduct(Product product) throws IOException {
        products.put(product.getProductId(), product);
        save();
    }

    private void load() {
        try {
            Map<String, Product> loaded = FileStorage.loadProducts();
            if (loaded != null) {
                products = new ConcurrentHashMap<>(loaded);
            }
        } catch (IOException e) {
            System.out.println("加载商品数据失败: " + e.getMessage());
        }
    }

    private void save() throws IOException {
        FileStorage.saveProducts(products);
    }
}
