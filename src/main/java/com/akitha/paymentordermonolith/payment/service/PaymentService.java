package com.akitha.paymentordermonolith.payment.service;

import com.akitha.paymentordermonolith.payment.dto.PaymentRequest;
import com.akitha.paymentordermonolith.payment.dto.PaymentResponse;

import java.util.List;

public interface PaymentService {

    PaymentResponse initiatePayment(PaymentRequest request);

    PaymentResponse getPaymentById(Long id);

    PaymentResponse getPaymentByReference(String reference);

    List<PaymentResponse> getPaymentsByOrderId(Long orderId);

    PaymentResponse confirmPayment(Long id, String transactionId);

    PaymentResponse failPayment(Long id);
}

