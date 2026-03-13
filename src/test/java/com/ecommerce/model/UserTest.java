package com.ecommerce.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class UserTest {
    
    @Test
    public void testUserConstructorAndGetters() {
        User user = new User("testuser", "hash123");
        assertEquals("testuser", user.getUsername());
        assertEquals("hash123", user.getPasswordHash());
    }
    
    @Test
    public void testUserSetters() {
        User user = new User();
        user.setUsername("newuser");
        user.setPasswordHash("newhash");
        assertEquals("newuser", user.getUsername());
        assertEquals("newhash", user.getPasswordHash());
    }
}
