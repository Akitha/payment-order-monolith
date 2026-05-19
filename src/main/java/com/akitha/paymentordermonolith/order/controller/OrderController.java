package com.akitha.paymentordermonolith.order.controller;

import com.akitha.paymentordermonolith.common.response.ApiResponse;
import com.akitha.paymentordermonolith.order.dto.OrderRequest;
import com.akitha.paymentordermonolith.order.dto.OrderResponse;
import com.akitha.paymentordermonolith.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody OrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderById(id)));
    }

    @GetMapping("/reference/{reference}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByReference(
            @PathVariable String reference) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderByReference(reference)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        return ResponseEntity.ok(ApiResponse.success(orderService.getAllOrders()));
    }

    @GetMapping("/customer/{email}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrdersByCustomer(
            @PathVariable String email) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrdersByCustomerEmail(email)));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Order cancelled successfully", orderService.cancelOrder(id)));
    }
}

