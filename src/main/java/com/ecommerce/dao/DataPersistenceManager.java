package com.ecommerce.dao;

import com.ecommerce.exception.DataPersistenceException;
import com.ecommerce.model.DataStore;
import com.ecommerce.model.Product;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class DataPersistenceManager {
    private static final String DATA_FILE = "data/ecommerce_data.json";
    private static final String TEMP_FILE = "data/ecommerce_data_temp.json";
    
    private final ObjectMapper objectMapper;
    private final ReadWriteLock lock;
    private DataStore dataStore;
    
    public DataPersistenceManager() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.lock = new ReentrantReadWriteLock();
        this.dataStore = new DataStore();
    }
    
    public void loadData() throws DataPersistenceException {
        lock.writeLock().lock();
        try {
            File file = new File(DATA_FILE);
            if (file.exists()) {
                dataStore = objectMapper.readValue(file, DataStore.class);
                System.out.println("数据加载成功，文件路径: " + file.getAbsolutePath());
            } else {
                initializeDefaultData();
                System.out.println("数据文件不存在，已初始化默认商品数据");
            }
        } catch (IOException e) {
            throw new DataPersistenceException("加载数据失败: " + e.getMessage(), e);
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    private void initializeDefaultData() {
        dataStore.getProducts().put("P001", new Product("P001", "手机", new BigDecimal("2999.00"), 10));
        dataStore.getProducts().put("P002", new Product("P002", "耳机", new BigDecimal("299.00"), 5));
        dataStore.getProducts().put("P003", new Product("P003", "充电器", new BigDecimal("59.00"), 2));
    }
    
    public void saveData() throws DataPersistenceException {
        lock.readLock().lock();
        try {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
            
            File tempFile = new File(TEMP_FILE);
            File targetFile = new File(DATA_FILE);
            
            objectMapper.writeValue(tempFile, dataStore);
            
            Path tempPath = tempFile.toPath();
            Path targetPath = targetFile.toPath();
            Files.move(tempPath, targetPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            
        } catch (IOException e) {
            throw new DataPersistenceException("保存数据失败: " + e.getMessage(), e);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public DataStore getDataStore() {
        lock.readLock().lock();
        try {
            return dataStore;
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public void acquireWriteLock() {
        lock.writeLock().lock();
    }
    
    public void releaseWriteLock() {
        lock.writeLock().unlock();
    }
}
