package com.example.simplestore.order;

import java.security.Principal;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.simplestore.cart.Cart;
import com.example.simplestore.cart.CartService;
import com.example.simplestore.order.dto.CheckoutForm;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    public OrderController(OrderService orderService, CartService cartService) {
        this.orderService = orderService;
        this.cartService = cartService;
    }

    @GetMapping("/orders")
    public String index(Principal principal, Model model) {
        model.addAttribute("orders", orderService.findUserOrders(principal.getName()));
        return "orders/index";
    }

    @GetMapping("/orders/{id}")
    public String details(@PathVariable Long id, Principal principal, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("order", orderService.findUserOrder(id, principal.getName()));
        } catch (OrderNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/orders";
        }

        return "orders/details";
    }

    @GetMapping("/checkout")
    public String checkoutForm(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getCart(session);
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Cart is empty.");
            return "redirect:/cart";
        }

        if (!model.containsAttribute("checkoutForm")) {
            model.addAttribute("checkoutForm", new CheckoutForm());
        }
        model.addAttribute("cart", cart);
        return "orders/checkout";
    }

    @PostMapping("/checkout")
    public String checkout(
            @Valid CheckoutForm checkoutForm,
            BindingResult bindingResult,
            Principal principal,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getCart(session);
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("message", "Cart is empty.");
            return "redirect:/cart";
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cart);
            return "orders/checkout";
        }

        try {
            Order order = orderService.checkout(principal.getName(), cart, checkoutForm);
            cartService.clear(session);
            return "redirect:/orders/confirmation/" + order.getId();
        } catch (CheckoutException ex) {
            bindingResult.reject("checkoutFailed", ex.getMessage());
            model.addAttribute("cart", cart);
            return "orders/checkout";
        }
    }

    @GetMapping("/orders/confirmation/{id}")
    public String confirmation(@PathVariable Long id, Principal principal, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("order", orderService.findUserOrder(id, principal.getName()));
        } catch (OrderNotFoundException ex) {
            redirectAttributes.addFlashAttribute("message", ex.getMessage());
            return "redirect:/orders";
        }

        return "orders/confirmation";
    }
}
