package com.ecommerce.dao;

import com.ecommerce.model.User;

import java.util.Map;

public class UserDao {
    private final DataPersistenceManager persistenceManager;
    
    public UserDao(DataPersistenceManager persistenceManager) {
        this.persistenceManager = persistenceManager;
    }
    
    public User findByUsername(String username) {
        Map<String, User> users = persistenceManager.getDataStore().getUsers();
        return users.get(username);
    }
    
    public void save(User user) {
        persistenceManager.acquireWriteLock();
        try {
            persistenceManager.getDataStore().getUsers().put(user.getUsername(), user);
        } finally {
            persistenceManager.releaseWriteLock();
        }
    }
    
    public boolean existsByUsername(String username) {
        return findByUsername(username) != null;
    }
}
