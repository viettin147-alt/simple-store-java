package com.example.simplestore.cart;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.product.Product;
import com.example.simplestore.product.ProductNotFoundException;
import com.example.simplestore.product.ProductRepository;

import jakarta.servlet.http.HttpSession;

@Service
public class CartService {

    private static final String CART_SESSION_KEY = "shopping_cart";

    private final ProductRepository productRepository;

    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Cart getCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    @Transactional(readOnly = true)
    public void addItem(HttpSession session, Long productId, int quantity) {
        if (quantity <= 0) {
            return;
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found."));

        CartItem item = new CartItem();
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setImageUrl(product.getImageUrl());
        item.setUnitPrice(product.getPrice());
        item.setQuantity(quantity);

        getCart(session).addItem(item);
    }

    public void updateQuantity(HttpSession session, Long productId, int quantity) {
        getCart(session).updateQuantity(productId, quantity);
    }

    public void removeItem(HttpSession session, Long productId) {
        getCart(session).removeItem(productId);
    }

    public void clear(HttpSession session) {
        getCart(session).clear();
    }
}
