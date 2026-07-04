package com.example.simplestore.admin;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.admin.dto.AdminCustomerForm;
import com.example.simplestore.admin.dto.AdminCustomerRow;
import com.example.simplestore.admin.mapper.AdminMapper;
import com.example.simplestore.common.text.TextNormalizer;
import com.example.simplestore.order.OrderRepository;
import com.example.simplestore.user.User;
import com.example.simplestore.user.UserRepository;

@Service
public class AdminCustomerService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final AdminMapper adminMapper;

    public AdminCustomerService(UserRepository userRepository, OrderRepository orderRepository, AdminMapper adminMapper) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.adminMapper = adminMapper;
    }

    @Transactional(readOnly = true)
    public List<AdminCustomerRow> findAll() {
        Map<Long, Long> orderCounts = orderRepository.countOrdersByUser().stream()
                .collect(Collectors.toMap(
                        OrderRepository.UserOrderCount::getUserId,
                        OrderRepository.UserOrderCount::getOrderCount));

        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "email")).stream()
                .map(user -> adminMapper.toCustomerRow(user, orderCounts.getOrDefault(user.getId(), 0L)))
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminCustomerForm getForm(Long id) {
        User user = getUser(id);
        AdminCustomerForm form = new AdminCustomerForm();
        form.setFullName(user.getFullName());
        return form;
    }

    @Transactional
    public void update(Long id, AdminCustomerForm form) {
        User user = getUser(id);
        user.setFullName(TextNormalizer.trimToEmpty(form.getFullName()));
    }

    @Transactional
    public void toggleLock(Long id) {
        User user = getUser(id);
        user.setAccountLocked(!user.isAccountLocked());
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new AdminCustomerNotFoundException("Customer not found."));
    }
}
