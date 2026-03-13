package com.ecommerce.service;

import com.ecommerce.dao.UserDAO;
import com.ecommerce.model.User;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserService {
    private UserDAO userDAO;
    private String currentUser;

    public UserService() {
        this.userDAO = UserDAO.getInstance();
        this.currentUser = null;
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256算法不可用", e);
        }
    }

    public void register(String username, String password) throws IllegalArgumentException, IOException {
        if (userDAO.exists(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        
        String passwordHash = hashPassword(password);
        User user = new User(username, passwordHash);
        userDAO.addUser(user);
    }

    public void login(String username, String password) throws IllegalArgumentException {
        User user = userDAO.getUser(username);
        if (user == null) {
            throw new IllegalArgumentException("用户名不存在");
        }
        
        String inputHash = hashPassword(password);
        if (!inputHash.equals(user.getPasswordHash())) {
            throw new IllegalArgumentException("密码错误");
        }
        
        this.currentUser = username;
    }

    public void logout() {
        this.currentUser = null;
    }

    public String getCurrentUser() {
        return currentUser;
    }

    public void requireLogin() throws IllegalStateException {
        if (currentUser == null) {
            throw new IllegalStateException("请先登录");
        }
    }
}
