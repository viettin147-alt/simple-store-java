package com.example.simplestore.order;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"items", "user"})
    List<Order> findAllByOrderByOrderDateDesc();

    @EntityGraph(attributePaths = {"items", "user"})
    List<Order> findByUserEmailIgnoreCaseOrderByOrderDateDesc(String email);

    @EntityGraph(attributePaths = {"items", "user"})
    Optional<Order> findByIdAndUserEmailIgnoreCase(Long id, String email);

    long countByStatus(OrderStatus status);

    long countByUserId(Long userId);

    @Query("""
            select coalesce(sum(o.totalAmount), 0)
            from Order o
            where o.status <> :excludedStatus
            """)
    java.math.BigDecimal sumTotalAmountWhereStatusNot(@Param("excludedStatus") OrderStatus excludedStatus);

    @Query("""
            select o.user.id as userId, count(o.id) as orderCount
            from Order o
            group by o.user.id
            """)
    List<UserOrderCount> countOrdersByUser();

    interface UserOrderCount {
        Long getUserId();

        long getOrderCount();
    }
}
