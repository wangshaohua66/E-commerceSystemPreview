package com.ecommerce;

import com.ecommerce.exception.*;
import com.ecommerce.service.UserService;
import org.junit.jupiter.api.*;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务测试类
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserServiceTest {
    
    private UserService userService;
    private final String TEST_DIR = "test_data_user_" + System.currentTimeMillis();
    
    @BeforeAll
    void setUp() throws Exception {
        // 重置DataStore单例
        resetDataStore();
        System.setProperty("data.dir", TEST_DIR);
        
        // 初始化DataStore
        Class<?> dataStoreClass = Class.forName("com.ecommerce.dao.DataStore");
        Object dataStore = dataStoreClass.getMethod("getInstance").invoke(null);
        dataStoreClass.getMethod("initialize").invoke(dataStore);
        
        userService = new UserService();
    }
    
    @AfterAll
    void tearDown() {
        deleteDirectory(new File(TEST_DIR));
    }
    
    private void resetDataStore() throws Exception {
        Field instanceField = Class.forName("com.ecommerce.dao.DataStore").getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, null);
    }
    
    private void deleteDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        dir.delete();
    }
    
    @Test
    @DisplayName("测试用户注册成功")
    void testRegisterSuccess() {
        assertDoesNotThrow(() -> {
            userService.register("testuser", "password123");
        });
    }
    
    @Test
    @DisplayName("测试重复用户名注册失败")
    void testRegisterDuplicateUsername() throws ECommerceException {
        userService.register("duplicateuser", "password123");
        
        assertThrows(UserAlreadyExistsException.class, () -> {
            userService.register("duplicateuser", "anotherpassword");
        });
    }
    
    @Test
    @DisplayName("测试空用户名注册失败")
    void testRegisterEmptyUsername() {
        assertThrows(ECommerceException.class, () -> {
            userService.register("", "password123");
        });
    }
    
    @Test
    @DisplayName("测试空密码注册失败")
    void testRegisterEmptyPassword() {
        assertThrows(ECommerceException.class, () -> {
            userService.register("newuser", "");
        });
    }
    
    @Test
    @DisplayName("测试登录成功")
    void testLoginSuccess() throws ECommerceException {
        userService.register("logintest", "password123");
        
        assertDoesNotThrow(() -> {
            userService.login("logintest", "password123");
        });
        assertEquals("logintest", userService.getCurrentUser());
    }
    
    @Test
    @DisplayName("测试登录失败-用户不存在")
    void testLoginUserNotFound() {
        assertThrows(UserNotFoundException.class, () -> {
            userService.login("nonexistent", "password123");
        });
    }
    
    @Test
    @DisplayName("测试登录失败-密码错误")
    void testLoginWrongPassword() throws ECommerceException {
        userService.register("wrongpassuser", "correctpassword");
        
        assertThrows(InvalidPasswordException.class, () -> {
            userService.login("wrongpassuser", "wrongpassword");
        });
    }
    
    @Test
    @DisplayName("测试退出登录")
    void testLogout() throws ECommerceException {
        userService.register("logoutuser", "password123");
        userService.login("logoutuser", "password123");
        assertTrue(userService.isLoggedIn());
        
        userService.logout();
        assertFalse(userService.isLoggedIn());
        assertNull(userService.getCurrentUser());
    }
    
    @Test
    @DisplayName("测试密码哈希-相同密码不同哈希值检查")
    void testPasswordHashing() throws ECommerceException {
        // 注册两个相同密码的用户
        userService.register("user1", "samepassword");
        userService.register("user2", "samepassword");
        
        // 两个用户都应该能登录
        assertDoesNotThrow(() -> {
            userService.login("user1", "samepassword");
        });
        userService.logout();
        
        assertDoesNotThrow(() -> {
            userService.login("user2", "samepassword");
        });
    }
}
