package com.ecommerce.dao;

import com.ecommerce.model.User;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserDAO {
    private Map<String, User> users;
    private static UserDAO instance;

    private UserDAO() {
        users = new ConcurrentHashMap<>();
        load();
    }

    public static synchronized UserDAO getInstance() {
        if (instance == null) {
            instance = new UserDAO();
        }
        return instance;
    }

    public boolean exists(String username) {
        return users.containsKey(username);
    }

    public void addUser(User user) throws IOException {
        users.put(user.getUsername(), user);
        save();
    }

    public User getUser(String username) {
        return users.get(username);
    }

    private void load() {
        try {
            Map<String, User> loaded = FileStorage.loadUsers();
            if (loaded != null) {
                users = new ConcurrentHashMap<>(loaded);
            }
        } catch (IOException e) {
            System.out.println("加载用户数据失败: " + e.getMessage());
        }
    }

    private void save() throws IOException {
        FileStorage.saveUsers(users);
    }
}
