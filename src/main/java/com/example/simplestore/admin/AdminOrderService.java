package com.example.simplestore.admin;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.admin.dto.AdminOrderRow;
import com.example.simplestore.admin.mapper.AdminMapper;
import com.example.simplestore.order.Order;
import com.example.simplestore.order.OrderNotFoundException;
import com.example.simplestore.order.OrderRepository;
import com.example.simplestore.order.OrderStatus;

@Service
public class AdminOrderService {

    private final OrderRepository orderRepository;
    private final AdminMapper adminMapper;

    public AdminOrderService(OrderRepository orderRepository, AdminMapper adminMapper) {
        this.orderRepository = orderRepository;
        this.adminMapper = adminMapper;
    }

    @Transactional(readOnly = true)
    public List<AdminOrderRow> findAll() {
        return orderRepository.findAllByOrderByOrderDateDesc().stream()
                .map(adminMapper::toOrderRow)
                .toList();
    }

    @Transactional
    public void updateStatus(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found."));
        order.setStatus(status);
    }

}
