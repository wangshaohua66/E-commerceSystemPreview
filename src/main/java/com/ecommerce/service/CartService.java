package com.ecommerce.service;

import com.ecommerce.dao.CartDao;
import com.ecommerce.dao.DataPersistenceManager;
import com.ecommerce.exception.*;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.ShoppingCart;

public class CartService {
    private final CartDao cartDao;
    private final ProductService productService;
    private final DataPersistenceManager persistenceManager;
    private final UserService userService;
    
    public CartService(CartDao cartDao, ProductService productService, 
                       DataPersistenceManager persistenceManager, UserService userService) {
        this.cartDao = cartDao;
        this.productService = productService;
        this.persistenceManager = persistenceManager;
        this.userService = userService;
    }
    
    private void checkLogin() throws NotLoggedInException {
        if (!userService.isLoggedIn()) {
            throw new NotLoggedInException();
        }
    }
    
    public void addToCart(String productId, int quantity) 
            throws NotLoggedInException, ProductNotFoundException, InsufficientStockException {
        checkLogin();
        
        Product product = productService.getProductById(productId);
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(product.getName(), product.getStock(), quantity);
        }
        
        String username = userService.getCurrentUser().getUsername();
        ShoppingCart cart = cartDao.getOrCreateCart(username);
        
        CartItem existingItem = cart.findItemByProductId(productId);
        int totalQuantity = quantity;
        if (existingItem != null) {
            totalQuantity = existingItem.getQuantity() + quantity;
            if (product.getStock() < totalQuantity) {
                throw new InsufficientStockException(product.getName(), product.getStock(), totalQuantity);
            }
        }
        
        CartItem newItem = new CartItem(productId, product.getName(), product.getPrice(), quantity);
        cart.addItem(newItem);
        cartDao.save(cart);
        
        try {
            persistenceManager.saveData();
        } catch (Exception e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
    }
    
    public ShoppingCart getCart() throws NotLoggedInException {
        checkLogin();
        
        String username = userService.getCurrentUser().getUsername();
        return cartDao.getOrCreateCart(username);
    }
    
    public void updateCartItemQuantity(String productId, int newQuantity) 
            throws NotLoggedInException, ProductNotFoundException, InsufficientStockException, CartItemNotFoundException {
        checkLogin();
        
        ShoppingCart cart = getCart();
        CartItem item = cart.findItemByProductId(productId);
        if (item == null) {
            throw new CartItemNotFoundException(productId);
        }
        
        if (newQuantity == 0) {
            removeFromCart(productId);
            return;
        }
        
        Product product = productService.getProductById(productId);
        if (product.getStock() < newQuantity) {
            throw new InsufficientStockException(product.getName(), product.getStock(), newQuantity);
        }
        
        item.setQuantity(newQuantity);
        cartDao.save(cart);
        
        try {
            persistenceManager.saveData();
        } catch (Exception e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
    }
    
    public void removeFromCart(String productId) throws NotLoggedInException, CartItemNotFoundException {
        checkLogin();
        
        ShoppingCart cart = getCart();
        CartItem item = cart.findItemByProductId(productId);
        if (item == null) {
            throw new CartItemNotFoundException(productId);
        }
        
        cart.removeItem(productId);
        cartDao.save(cart);
        
        try {
            persistenceManager.saveData();
        } catch (Exception e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
    }
    
    public void clearCart() throws NotLoggedInException {
        checkLogin();
        
        ShoppingCart cart = getCart();
        cart.clear();
        cartDao.save(cart);
        
        try {
            persistenceManager.saveData();
        } catch (Exception e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
    }
}
