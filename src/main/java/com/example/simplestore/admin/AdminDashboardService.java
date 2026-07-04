package com.example.simplestore.admin;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.admin.dto.AdminDashboardStats;
import com.example.simplestore.category.CategoryRepository;
import com.example.simplestore.order.OrderRepository;
import com.example.simplestore.order.OrderStatus;
import com.example.simplestore.product.ProductRepository;
import com.example.simplestore.user.UserRepository;

@Service
public class AdminDashboardService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public AdminDashboardService(
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            OrderRepository orderRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardStats getStats() {
        return new AdminDashboardStats(
                categoryRepository.count(),
                productRepository.count(),
                userRepository.count(),
                orderRepository.count(),
                orderRepository.countByStatus(OrderStatus.PENDING),
                orderRepository.countByStatus(OrderStatus.DELIVERED),
                orderRepository.sumTotalAmountWhereStatusNot(OrderStatus.CANCELLED));
    }
}
