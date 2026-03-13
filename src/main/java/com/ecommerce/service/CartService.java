package com.ecommerce.service;

import com.ecommerce.dao.DataStore;
import com.ecommerce.exception.*;
import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车服务类
 */
public class CartService {
    private final DataStore dataStore;
    private final ProductService productService;
    
    public CartService() {
        this.dataStore = DataStore.getInstance();
        this.productService = new ProductService();
    }
    
    /**
     * 获取用户的购物车（如果不存在则创建）
     */
    public Cart getCart(String username) {
        Cart cart = dataStore.getCarts().get(username);
        if (cart == null) {
            cart = new Cart(username);
            dataStore.getCarts().put(username, cart);
            dataStore.saveCarts();
        }
        return cart;
    }
    
    /**
     * 添加商品到购物车
     */
    public synchronized void addToCart(String username, String productId, int quantity) 
            throws ECommerceException {
        if (quantity <= 0) {
            throw new ECommerceException("数量必须大于0");
        }
        
        Product product = productService.getProduct(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId);
        }
        
        // 检查库存（购物车已有数量 + 新增数量）
        Cart cart = getCart(username);
        int currentQty = cart.getQuantity(productId);
        int totalQty = currentQty + quantity;
        
        if (!productService.checkStock(productId, totalQty)) {
            throw new InsufficientStockException(product.getName(), product.getStock(), totalQty);
        }
        
        // 添加到购物车
        CartItem item = new CartItem(productId, product.getName(), product.getPrice(), quantity);
        cart.addItem(item);
        
        // 保存购物车
        dataStore.saveCarts();
    }
    
    /**
     * 修改购物车商品数量
     */
    public synchronized void updateQuantity(String username, String productId, int newQuantity) 
            throws ECommerceException {
        Cart cart = getCart(username);
        
        if (newQuantity < 0) {
            throw new ECommerceException("数量不能为负数");
        }
        
        // 如果新数量为0，直接移除
        if (newQuantity == 0) {
            cart.removeItem(productId);
            dataStore.saveCarts();
            return;
        }
        
        // 检查商品是否存在
        Product product = productService.getProduct(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId);
        }
        
        // 检查库存
        if (!productService.checkStock(productId, newQuantity)) {
            throw new InsufficientStockException(product.getName(), product.getStock(), newQuantity);
        }
        
        // 更新数量
        boolean updated = cart.updateQuantity(productId, newQuantity);
        if (!updated) {
            throw new ECommerceException("购物车中没有该商品");
        }
        
        dataStore.saveCarts();
    }
    
    /**
     * 从购物车移除商品
     */
    public synchronized void removeFromCart(String username, String productId) throws ECommerceException {
        Cart cart = getCart(username);
        boolean removed = cart.removeItem(productId);
        if (!removed) {
            throw new ECommerceException("购物车中没有该商品");
        }
        dataStore.saveCarts();
    }
    
    /**
     * 清空购物车
     */
    public synchronized void clearCart(String username) {
        Cart cart = getCart(username);
        cart.clear();
        dataStore.saveCarts();
    }
    
    /**
     * 查看购物车
     */
    public Cart viewCart(String username) {
        return getCart(username);
    }
    
    /**
     * 获取购物车商品列表
     */
    public List<CartItem> getCartItems(String username) {
        return getCart(username).getItemList();
    }
    
    /**
     * 计算购物车总价
     */
    public BigDecimal getCartTotal(String username) {
        return getCart(username).getTotalPrice();
    }
    
    /**
     * 检查购物车是否为空
     */
    public boolean isCartEmpty(String username) {
        return getCart(username).isEmpty();
    }
}
