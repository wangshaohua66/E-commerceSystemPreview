package com.ecommerce.service;

import com.ecommerce.dao.DataPersistenceManager;
import com.ecommerce.dao.UserDao;
import com.ecommerce.exception.AuthenticationFailedException;
import com.ecommerce.exception.UserAlreadyExistsException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("用户服务测试")
class UserServiceTest {
    
    private UserService userService;
    private DataPersistenceManager persistenceManager;
    
    @TempDir
    Path tempDir;
    
    @BeforeEach
    void setUp() throws Exception {
        File dataDir = tempDir.toFile();
        System.setProperty("user.dir", dataDir.getAbsolutePath());
        
        persistenceManager = new DataPersistenceManager();
        persistenceManager.loadData();
        
        UserDao userDao = new UserDao(persistenceManager);
        userService = new UserService(userDao, persistenceManager);
    }
    
    @Test
    @DisplayName("测试用户注册成功")
    void testRegisterSuccess() throws Exception {
        assertDoesNotThrow(() -> userService.register("testuser", "password123"));
        assertTrue(userService.getUserDao().existsByUsername("testuser"));
    }
    
    @Test
    @DisplayName("测试用户名重复注册失败")
    void testRegisterDuplicateUsername() throws Exception {
        userService.register("testuser", "password123");
        assertThrows(UserAlreadyExistsException.class, () -> 
            userService.register("testuser", "anotherpassword"));
    }
    
    @Test
    @DisplayName("测试登录成功")
    void testLoginSuccess() throws Exception {
        userService.register("testuser", "password123");
        assertDoesNotThrow(() -> userService.login("testuser", "password123"));
        assertTrue(userService.isLoggedIn());
        assertEquals("testuser", userService.getCurrentUser().getUsername());
    }
    
    @Test
    @DisplayName("测试登录失败-用户名不存在")
    void testLoginFailUserNotExist() {
        assertThrows(AuthenticationFailedException.class, () -> 
            userService.login("nonexistent", "password"));
    }
    
    @Test
    @DisplayName("测试登录失败-密码错误")
    void testLoginFailWrongPassword() throws Exception {
        userService.register("testuser", "password123");
        assertThrows(AuthenticationFailedException.class, () -> 
            userService.login("testuser", "wrongpassword"));
    }
    
    @Test
    @DisplayName("测试登出")
    void testLogout() throws Exception {
        userService.register("testuser", "password123");
        userService.login("testuser", "password123");
        assertTrue(userService.isLoggedIn());
        
        userService.logout();
        assertFalse(userService.isLoggedIn());
        assertNull(userService.getCurrentUser());
    }
    
    @Test
    @DisplayName("测试密码哈希")
    void testPasswordHash() throws Exception {
        userService.register("user1", "password");
        userService.register("user2", "password");
        
        String hash1 = userService.getUserDao().findByUsername("user1").getPasswordHash();
        String hash2 = userService.getUserDao().findByUsername("user2").getPasswordHash();
        
        assertEquals(hash1, hash2);
        assertEquals(64, hash1.length());
    }
}
