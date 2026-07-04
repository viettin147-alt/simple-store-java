package com.example.simplestore.cart;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.simplestore.product.ProductNotFoundException;

import jakarta.servlet.http.HttpSession;

@Controller
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/cart")
    public String index(HttpSession session, Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        return "cart/index";
    }

    @PostMapping("/cart/items")
    public String addItem(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            cartService.addItem(session, productId, quantity);
            redirectAttributes.addFlashAttribute("message", "Item added to cart.");
        } catch (ProductNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
        }

        return "redirect:/cart";
    }

    @PostMapping("/cart/items/{productId}")
    public String updateQuantity(
            @PathVariable Long productId,
            @RequestParam int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        cartService.updateQuantity(session, productId, quantity);
        redirectAttributes.addFlashAttribute("message", "Cart updated.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/items/{productId}/remove")
    public String removeItem(
            @PathVariable Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        cartService.removeItem(session, productId);
        redirectAttributes.addFlashAttribute("message", "Item removed.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clear(HttpSession session, RedirectAttributes redirectAttributes) {
        cartService.clear(session);
        redirectAttributes.addFlashAttribute("message", "Cart cleared.");
        return "redirect:/cart";
    }
}
