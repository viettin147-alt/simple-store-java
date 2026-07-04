package com.example.simplestore.cart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.simplestore.product.Product;
import com.example.simplestore.product.ProductRepository;

import org.mockito.Mockito;

class CartControllerE2ETest {

    @Test
    void cartHttpFlow_addUpdateAndRemoveItem_keepsSessionCartConsistent() throws Exception {
        ProductRepository productRepository = Mockito.mock(ProductRepository.class);
        CartService cartService = new CartService(productRepository);
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new CartController(cartService))
                .build();
        MockHttpSession session = new MockHttpSession();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(1L, "Wireless Headphones", "199.99")));

        mockMvc.perform(post("/cart/items")
                        .session(session)
                        .param("productId", "1")
                        .param("quantity", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        mockMvc.perform(post("/cart/items/1")
                        .session(session)
                        .param("quantity", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        Cart cartAfterUpdate = (Cart) session.getAttribute("shopping_cart");
        assertThat(cartAfterUpdate.getItem(1L).getQuantity()).isEqualTo(3);
        assertThat(cartAfterUpdate.getTotal()).isEqualByComparingTo("599.97");

        mockMvc.perform(post("/cart/items/1/remove").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/cart"));

        Cart cartAfterRemove = (Cart) session.getAttribute("shopping_cart");
        assertThat(cartAfterRemove.isEmpty()).isTrue();
    }

    private Product product(Long id, String name, String price) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription("Premium wireless headphones with noise cancellation");
        product.setImageUrl("/images/products/headphones.jpg");
        product.setPrice(new BigDecimal(price));
        product.setStock(50);
        return product;
    }
}
