package com.ecommerce.dao;

import com.ecommerce.model.User;
import com.ecommerce.model.Product;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class FileStorage {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.json";
    private static final String PRODUCTS_FILE = DATA_DIR + "/products.json";
    private static final String CARTS_FILE = DATA_DIR + "/carts.json";
    private static final String ORDERS_FILE = DATA_DIR + "/orders.json";
    
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(java.time.LocalDateTime.class, new LocalDateTimeAdapter())
            .create();
    
    private static final ReentrantLock lock = new ReentrantLock();

    static {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private static void saveToFile(Object data, String filename) throws IOException {
        lock.lock();
        try {
            File tempFile = File.createTempFile("temp", ".json", new File(DATA_DIR));
            try (FileWriter writer = new FileWriter(tempFile)) {
                gson.toJson(data, writer);
            }
            
            File destFile = new File(filename);
            if (!tempFile.renameTo(destFile)) {
                try (FileWriter writer = new FileWriter(destFile)) {
                    gson.toJson(data, writer);
                }
                tempFile.delete();
            }
        } finally {
            lock.unlock();
        }
    }

    private static <T> T loadFromFile(String filename, Type type) throws IOException {
        lock.lock();
        try {
            File file = new File(filename);
            if (!file.exists()) {
                return null;
            }
            try (FileReader reader = new FileReader(file)) {
                return gson.fromJson(reader, type);
            }
        } finally {
            lock.unlock();
        }
    }

    public static void saveUsers(Map<String, User> users) throws IOException {
        saveToFile(users, USERS_FILE);
    }

    public static Map<String, User> loadUsers() throws IOException {
        Type type = new TypeToken<Map<String, User>>(){}.getType();
        return loadFromFile(USERS_FILE, type);
    }

    public static void saveProducts(Map<String, Product> products) throws IOException {
        saveToFile(products, PRODUCTS_FILE);
    }

    public static Map<String, Product> loadProducts() throws IOException {
        Type type = new TypeToken<Map<String, Product>>(){}.getType();
        return loadFromFile(PRODUCTS_FILE, type);
    }

    public static void saveCarts(Map<String, Map<String, CartItem>> carts) throws IOException {
        saveToFile(carts, CARTS_FILE);
    }

    public static Map<String, Map<String, CartItem>> loadCarts() throws IOException {
        Type type = new TypeToken<Map<String, Map<String, CartItem>>>(){}.getType();
        return loadFromFile(CARTS_FILE, type);
    }

    public static void saveOrders(Map<String, List<Order>> orders) throws IOException {
        saveToFile(orders, ORDERS_FILE);
    }

    public static Map<String, List<Order>> loadOrders() throws IOException {
        Type type = new TypeToken<Map<String, List<Order>>>(){}.getType();
        return loadFromFile(ORDERS_FILE, type);
    }
}
