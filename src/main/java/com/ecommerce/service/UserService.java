package com.ecommerce.service;

import com.ecommerce.dao.DataStore;
import com.ecommerce.exception.*;
import com.ecommerce.model.User;
import com.ecommerce.util.PasswordUtil;

import java.util.Map;

/**
 * 用户服务类
 */
public class UserService {
    private final DataStore dataStore;
    private String currentUser;
    
    public UserService() {
        this.dataStore = DataStore.getInstance();
    }
    
    /**
     * 用户注册
     */
    public synchronized void register(String username, String password) throws ECommerceException {
        if (username == null || username.trim().isEmpty()) {
            throw new ECommerceException("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            throw new ECommerceException("密码不能为空");
        }
        
        Map<String, User> users = dataStore.getUsers();
        if (users.containsKey(username)) {
            throw new UserAlreadyExistsException(username);
        }
        
        String passwordHash = PasswordUtil.hash(password);
        User user = new User(username, passwordHash);
        users.put(username, user);
        
        // 保存数据
        dataStore.saveUsers();
    }
    
    /**
     * 用户登录
     */
    public synchronized void login(String username, String password) throws ECommerceException {
        if (username == null || username.trim().isEmpty()) {
            throw new ECommerceException("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            throw new ECommerceException("密码不能为空");
        }
        
        Map<String, User> users = dataStore.getUsers();
        User user = users.get(username);
        if (user == null) {
            throw new UserNotFoundException(username);
        }
        
        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            throw new InvalidPasswordException();
        }
        
        this.currentUser = username;
    }
    
    /**
     * 退出登录
     */
    public void logout() {
        this.currentUser = null;
    }
    
    /**
     * 获取当前登录用户
     */
    public String getCurrentUser() {
        return currentUser;
    }
    
    /**
     * 检查是否已登录
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * 检查是否已登录，未登录则抛出异常
     */
    public void checkLoggedIn() throws NotLoggedInException {
        if (!isLoggedIn()) {
            throw new NotLoggedInException();
        }
    }
}
