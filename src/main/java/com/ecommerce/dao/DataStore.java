package com.ecommerce.dao;

import com.ecommerce.model.*;
import com.ecommerce.util.JsonUtil;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 数据存储类（负责内存存储和文件持久化）
 * 使用单例模式
 */
public class DataStore {
    private static String DATA_DIR = "data";
    private String usersFile;
    private String productsFile;
    private String cartsFile;
    private String ordersFile;
    
    private static DataStore instance;
    
    // 内存数据存储（线程安全）
    private final Map<String, User> users;
    private final Map<String, Product> products;
    private final Map<String, Cart> carts;      // key: username
    private final Map<String, Order> orders;    // key: orderId
    private final Map<String, List<String>> userOrders; // key: username, value: orderIds
    
    private DataStore() {
        this.users = new ConcurrentHashMap<>();
        this.products = new ConcurrentHashMap<>();
        this.carts = new ConcurrentHashMap<>();
        this.orders = new ConcurrentHashMap<>();
        this.userOrders = new ConcurrentHashMap<>();
        updateFilePaths();
    }
    
    private void updateFilePaths() {
        // 检查系统属性，用于测试
        String testDir = System.getProperty("data.dir");
        if (testDir != null) {
            DATA_DIR = testDir;
        }
        this.usersFile = DATA_DIR + "/users.json";
        this.productsFile = DATA_DIR + "/products.json";
        this.cartsFile = DATA_DIR + "/carts.json";
        this.ordersFile = DATA_DIR + "/orders.json";
    }
    
    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }
    
    /**
     * 重置实例（仅用于测试）
     */
    public static synchronized void resetInstance() {
        instance = null;
    }
    
    /**
     * 初始化数据目录和默认数据
     */
    public void initialize() {
        updateFilePaths();
        
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        loadData();
        
        // 如果没有商品数据，初始化默认商品
        if (products.isEmpty()) {
            initializeDefaultProducts();
            saveProducts();
        }
    }
    
    /**
     * 初始化默认商品
     */
    private void initializeDefaultProducts() {
        products.put("P001", new Product("P001", "手机", new BigDecimal("2999.00"), 10));
        products.put("P002", new Product("P002", "耳机", new BigDecimal("299.00"), 5));
        products.put("P003", new Product("P003", "充电器", new BigDecimal("59.00"), 2));
        System.out.println("已初始化默认商品数据");
    }
    
    /**
     * 加载所有数据
     */
    private void loadData() {
        loadUsers();
        loadProducts();
        loadCarts();
        loadOrders();
    }
    
    /**
     * 保存所有数据
     */
    public void saveAll() {
        saveUsers();
        saveProducts();
        saveCarts();
        saveOrders();
    }
    
    // ==================== 用户数据操作 ====================
    
    private void loadUsers() {
        File file = new File(usersFile);
        if (!file.exists()) return;
        
        try {
            String content = readFileToString(file);
            if (content.isEmpty()) return;
            
            Type type = new TypeToken<Map<String, User>>(){}.getType();
            Map<String, User> loaded = JsonUtil.fromJson(content, type);
            if (loaded != null) {
                users.putAll(loaded);
            }
        } catch (IOException e) {
            System.err.println("加载用户数据失败: " + e.getMessage());
        }
    }
    
    public void saveUsers() {
        saveToFile(usersFile, users);
    }
    
    public Map<String, User> getUsers() {
        return users;
    }
    
    // ==================== 商品数据操作 ====================
    
    private void loadProducts() {
        File file = new File(productsFile);
        if (!file.exists()) return;
        
        try {
            String content = readFileToString(file);
            if (content.isEmpty()) return;
            
            Type type = new TypeToken<Map<String, Product>>(){}.getType();
            Map<String, Product> loaded = JsonUtil.fromJson(content, type);
            if (loaded != null) {
                products.putAll(loaded);
            }
        } catch (IOException e) {
            System.err.println("加载商品数据失败: " + e.getMessage());
        }
    }
    
    public void saveProducts() {
        saveToFile(productsFile, products);
    }
    
    public Map<String, Product> getProducts() {
        return products;
    }
    
    // ==================== 购物车数据操作 ====================
    
    private void loadCarts() {
        File file = new File(cartsFile);
        if (!file.exists()) return;
        
        try {
            String content = readFileToString(file);
            if (content.isEmpty()) return;
            
            Type type = new TypeToken<Map<String, Cart>>(){}.getType();
            Map<String, Cart> loaded = JsonUtil.fromJson(content, type);
            if (loaded != null) {
                carts.putAll(loaded);
            }
        } catch (IOException e) {
            System.err.println("加载购物车数据失败: " + e.getMessage());
        }
    }
    
    public void saveCarts() {
        saveToFile(cartsFile, carts);
    }
    
    public Map<String, Cart> getCarts() {
        return carts;
    }
    
    // ==================== 订单数据操作 ====================
    
    private void loadOrders() {
        File file = new File(ordersFile);
        if (!file.exists()) return;
        
        try {
            String content = readFileToString(file);
            if (content.isEmpty()) return;
            
            Type type = new TypeToken<Map<String, Order>>(){}.getType();
            Map<String, Order> loadedOrders = JsonUtil.fromJson(content, type);
            if (loadedOrders != null) {
                orders.putAll(loadedOrders);
                // 重建用户订单索引
                for (Order order : loadedOrders.values()) {
                    userOrders.computeIfAbsent(order.getUsername(), k -> new ArrayList<>())
                             .add(order.getOrderId());
                }
            }
        } catch (IOException e) {
            System.err.println("加载订单数据失败: " + e.getMessage());
        }
    }
    
    public void saveOrders() {
        saveToFile(ordersFile, orders);
    }
    
    public Map<String, Order> getOrders() {
        return orders;
    }
    
    public Map<String, List<String>> getUserOrders() {
        return userOrders;
    }
    
    // ==================== 通用方法 ====================
    
    /**
     * 读取文件内容为字符串
     */
    private String readFileToString(File file) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
    
    /**
     * 安全地保存数据到文件（先写临时文件，再替换）
     */
    private void saveToFile(String filename, Object data) {
        File file = new File(filename);
        File tempFile = new File(filename + ".tmp");
        
        try {
            // 写入临时文件
            try (Writer writer = new FileWriter(tempFile)) {
                writer.write(JsonUtil.toJson(data));
            }
            
            // 原子替换
            Path tempPath = tempFile.toPath();
            Path targetPath = file.toPath();
            Files.move(tempPath, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("保存数据到 " + filename + " 失败: " + e.getMessage());
            // 清理临时文件
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }
}
