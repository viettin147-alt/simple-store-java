package com.example.simplestore.common.web;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.simplestore.cart.CartService;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class LayoutModelAdvice {

    private final CartService cartService;

    public LayoutModelAdvice(CartService cartService) {
        this.cartService = cartService;
    }

    @ModelAttribute("cartCount")
    public int cartCount(HttpSession session) {
        return cartService.getCart(session).getItemCount();
    }
}
