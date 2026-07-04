package com.example.simplestore.order;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.cart.Cart;
import com.example.simplestore.cart.CartItem;
import com.example.simplestore.common.text.TextNormalizer;
import com.example.simplestore.order.dto.CheckoutForm;
import com.example.simplestore.product.Product;
import com.example.simplestore.product.ProductRepository;
import com.example.simplestore.user.User;
import com.example.simplestore.user.UserRepository;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Order checkout(String userEmail, Cart cart, CheckoutForm form) {
        if (cart.isEmpty()) {
            throw new CheckoutException("Cart is empty.");
        }

        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new CheckoutException("Authenticated user was not found."));

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(Instant.now());
        order.setStatus(OrderStatus.PENDING);
        order.setShippingAddress(TextNormalizer.trimToEmpty(form.getShippingAddress()));

        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepository.findByIdForUpdate(cartItem.getProductId())
                    .orElseThrow(() -> new CheckoutException("Product no longer exists: " + cartItem.getProductName()));

            if (product.getStock() < cartItem.getQuantity()) {
                throw new CheckoutException("Not enough stock for " + product.getName() + ".");
            }

            product.setStock(product.getStock() - cartItem.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(product.getPrice());
            order.addItem(orderItem);
        }

        order.setTotalAmount(order.getItems().stream()
                .map(OrderItem::getSubtotal)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));

        Order savedOrder = orderRepository.save(order);
        log.info("Created order {} for user {}", savedOrder.getId(), userEmail);
        return savedOrder;
    }

    @Transactional(readOnly = true)
    public List<Order> findUserOrders(String userEmail) {
        return orderRepository.findByUserEmailIgnoreCaseOrderByOrderDateDesc(userEmail);
    }

    @Transactional(readOnly = true)
    public Order findUserOrder(Long id, String userEmail) {
        return orderRepository.findByIdAndUserEmailIgnoreCase(id, userEmail)
                .orElseThrow(() -> new OrderNotFoundException("Order not found."));
    }
}
