package com.akitha.paymentordermonolith.payment.controller;

import com.akitha.paymentordermonolith.common.response.ApiResponse;
import com.akitha.paymentordermonolith.payment.dto.PaymentRequest;
import com.akitha.paymentordermonolith.payment.dto.PaymentResponse;
import com.akitha.paymentordermonolith.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.initiatePayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment initiated successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentById(id)));
    }

    @GetMapping("/reference/{reference}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByReference(
            @PathVariable String reference) {
        return ResponseEntity.ok(
                ApiResponse.success(paymentService.getPaymentByReference(reference)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<List<PaymentResponse>>> getPaymentsByOrder(
            @PathVariable Long orderId) {
        return ResponseEntity.ok(
                ApiResponse.success(paymentService.getPaymentsByOrderId(orderId)));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse<PaymentResponse>> confirmPayment(
            @PathVariable Long id,
            @RequestParam String transactionId) {
        return ResponseEntity.ok(
                ApiResponse.success("Payment confirmed", paymentService.confirmPayment(id, transactionId)));
    }

    @PatchMapping("/{id}/fail")
    public ResponseEntity<ApiResponse<PaymentResponse>> failPayment(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.success("Payment marked as failed", paymentService.failPayment(id)));
    }
}

