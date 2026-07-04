package com.example.simplestore.cart;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CartUnitTest {

    @Test
    void addItem_whenProductAlreadyExists_accumulatesQuantityAndTotal() {
        Cart cart = new Cart();

        cart.addItem(cartItem(1L, "Wireless Headphones", "199.99", 1));
        cart.addItem(cartItem(1L, "Wireless Headphones", "199.99", 2));

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItem(1L).getQuantity()).isEqualTo(3);
        assertThat(cart.getItemCount()).isEqualTo(3);
        assertThat(cart.getTotal()).isEqualByComparingTo("599.97");
    }

    private CartItem cartItem(Long productId, String productName, String unitPrice, int quantity) {
        CartItem item = new CartItem();
        item.setProductId(productId);
        item.setProductName(productName);
        item.setImageUrl("/images/products/placeholder.jpg");
        item.setUnitPrice(new BigDecimal(unitPrice));
        item.setQuantity(quantity);
        return item;
    }
}
