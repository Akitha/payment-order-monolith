package com.akitha.paymentordermonolith.order.repository;

import com.akitha.paymentordermonolith.order.entity.Order;
import com.akitha.paymentordermonolith.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderReference(String orderReference);

    List<Order> findByCustomerEmail(String customerEmail);

    List<Order> findByStatus(OrderStatus status);

    boolean existsByOrderReference(String orderReference);
}

