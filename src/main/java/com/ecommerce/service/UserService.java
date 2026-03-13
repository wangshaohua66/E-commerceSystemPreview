package com.ecommerce.service;

import com.ecommerce.dao.DataPersistenceManager;
import com.ecommerce.dao.UserDao;
import com.ecommerce.exception.AuthenticationFailedException;
import com.ecommerce.exception.UserAlreadyExistsException;
import com.ecommerce.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserService {
    private final UserDao userDao;
    private final DataPersistenceManager persistenceManager;
    private User currentUser;
    
    public UserService(UserDao userDao, DataPersistenceManager persistenceManager) {
        this.userDao = userDao;
        this.persistenceManager = persistenceManager;
    }
    
    public void register(String username, String password) throws UserAlreadyExistsException {
        if (userDao.existsByUsername(username)) {
            throw new UserAlreadyExistsException(username);
        }
        
        String passwordHash = hashPassword(password);
        User user = new User(username, passwordHash);
        userDao.save(user);
        
        try {
            persistenceManager.saveData();
        } catch (Exception e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
    }
    
    public void login(String username, String password) throws AuthenticationFailedException {
        User user = userDao.findByUsername(username);
        if (user == null) {
            throw new AuthenticationFailedException();
        }
        
        String passwordHash = hashPassword(password);
        if (!user.getPasswordHash().equals(passwordHash)) {
            throw new AuthenticationFailedException();
        }
        
        currentUser = user;
    }
    
    public void logout() {
        currentUser = null;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public UserDao getUserDao() {
        return userDao;
    }
    
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 算法不可用", e);
        }
    }
}
