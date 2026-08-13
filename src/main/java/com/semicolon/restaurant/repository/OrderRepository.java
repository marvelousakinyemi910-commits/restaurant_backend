package com.semicolon.restaurant.repository;

import com.semicolon.restaurant.entity.Order;
import com.semicolon.restaurant.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBranch_Id(Long branchId);
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByBranch_IdAndStatus(Long branchId, OrderStatus status);
    List<Order> findByCustomerId(Long customerId);
}
