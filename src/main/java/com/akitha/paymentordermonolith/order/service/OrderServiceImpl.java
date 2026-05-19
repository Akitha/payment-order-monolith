package com.akitha.paymentordermonolith.order.service;

import com.akitha.paymentordermonolith.common.exception.BusinessException;
import com.akitha.paymentordermonolith.common.exception.ResourceNotFoundException;
import com.akitha.paymentordermonolith.order.dto.OrderRequest;
import com.akitha.paymentordermonolith.order.dto.OrderResponse;
import com.akitha.paymentordermonolith.order.entity.Order;
import com.akitha.paymentordermonolith.order.entity.OrderStatus;
import com.akitha.paymentordermonolith.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerEmail());

        String reference = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Order order = Order.builder()
                .orderReference(reference)
                .customerEmail(request.getCustomerEmail())
                .customerName(request.getCustomerName())
                .totalAmount(request.getTotalAmount())
                .status(OrderStatus.PENDING)
                .build();

        Order saved = orderRepository.save(order);
        log.info("Order created with reference: {}", saved.getOrderReference());
        return mapToResponse(saved);
    }

    @Override
    public OrderResponse getOrderById(Long id) {
        return mapToResponse(findOrderById(id));
    }

    @Override
    public OrderResponse getOrderByReference(String reference) {
        Order order = orderRepository.findByOrderReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "reference", reference));
        return mapToResponse(order);
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderResponse> getOrdersByCustomerEmail(String email) {
        return orderRepository.findByCustomerEmail(email).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long id) {
        Order order = findOrderById(id);
        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException(
                    "Cannot cancel an order with status: " + order.getStatus());
        }
        order.setStatus(OrderStatus.CANCELLED);
        return mapToResponse(orderRepository.save(order));
    }

    private Order findOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderReference(order.getOrderReference())
                .customerEmail(order.getCustomerEmail())
                .customerName(order.getCustomerName())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}

