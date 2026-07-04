package com.example.simplestore.cart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;

import com.example.simplestore.product.Product;
import com.example.simplestore.product.ProductRepository;

import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class CartServiceIntegrationTest {

    @Mock
    private ProductRepository productRepository;

    @Test
    void addItem_loadsProductSnapshotAndStoresItInSessionCart() {
        CartService cartService = new CartService(productRepository);
        MockHttpSession session = new MockHttpSession();
        Product product = product(1L, "Wireless Headphones", "199.99");
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        cartService.addItem(session, 1L, 2);

        Cart cart = cartService.getCart(session);
        CartItem item = cart.getItem(1L);
        assertThat(item).isNotNull();
        assertThat(item.getProductName()).isEqualTo("Wireless Headphones");
        assertThat(item.getUnitPrice()).isEqualByComparingTo("199.99");
        assertThat(item.getQuantity()).isEqualTo(2);
        assertThat(cart.getTotal()).isEqualByComparingTo("399.98");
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
