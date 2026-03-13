package com.ecommerce.service;

import com.ecommerce.dao.CartDAO;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;

public class CartService {
    private CartDAO cartDAO;
    private UserService userService;
    private ProductService productService;

    public CartService(UserService userService, ProductService productService) {
        this.cartDAO = CartDAO.getInstance();
        this.userService = userService;
        this.productService = productService;
    }

    public void addToCart(String productId, int quantity) throws IllegalArgumentException, IOException {
        userService.requireLogin();
        if (quantity <= 0) {
            throw new IllegalArgumentException("商品数量必须大于0");
        }
        
        Product product = productService.requireProductExists(productId);
        productService.checkStock(productId, quantity);
        
        String username = userService.getCurrentUser();
        Map<String, CartItem> cart = cartDAO.getCartMap(username);
        CartItem existing = cart.get(productId);
        int totalQuantity = quantity + (existing != null ? existing.getQuantity() : 0);
        
        productService.checkStock(productId, totalQuantity);
        
        CartItem item = new CartItem(productId, product.getName(), product.getPrice(), quantity);
        cartDAO.addToCart(username, item);
    }

    public Collection<CartItem> getCartItems() {
        userService.requireLogin();
        return cartDAO.getCartItems(userService.getCurrentUser());
    }

    public void updateQuantity(String productId, int newQuantity) throws IllegalArgumentException, IOException {
        userService.requireLogin();
        String username = userService.getCurrentUser();
        Map<String, CartItem> cart = cartDAO.getCartMap(username);
        
        if (!cart.containsKey(productId)) {
            throw new IllegalArgumentException("购物车中没有该商品");
        }
        
        if (newQuantity > 0) {
            productService.checkStock(productId, newQuantity);
            CartItem item = cart.get(productId);
            item.setQuantity(newQuantity);
            cartDAO.updateCartItem(username, item);
        } else {
            cartDAO.removeFromCart(username, productId);
        }
    }

    public void removeFromCart(String productId) throws IllegalArgumentException, IOException {
        userService.requireLogin();
        String username = userService.getCurrentUser();
        Map<String, CartItem> cart = cartDAO.getCartMap(username);
        
        if (!cart.containsKey(productId)) {
            throw new IllegalArgumentException("购物车中没有该商品");
        }
        
        cartDAO.removeFromCart(username, productId);
    }

    public void clearCart() throws IOException {
        userService.requireLogin();
        cartDAO.clearCart(userService.getCurrentUser());
    }

    public boolean isCartEmpty() {
        userService.requireLogin();
        return cartDAO.getCartItems(userService.getCurrentUser()).isEmpty();
    }
}
