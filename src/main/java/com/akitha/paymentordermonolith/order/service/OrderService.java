package com.akitha.paymentordermonolith.order.service;

import com.akitha.paymentordermonolith.order.dto.OrderRequest;
import com.akitha.paymentordermonolith.order.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(OrderRequest request);

    OrderResponse getOrderById(Long id);

    OrderResponse getOrderByReference(String reference);

    List<OrderResponse> getAllOrders();

    List<OrderResponse> getOrdersByCustomerEmail(String email);

    OrderResponse cancelOrder(Long id);
}

