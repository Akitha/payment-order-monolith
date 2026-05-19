package com.akitha.paymentordermonolith.payment.service;

import com.akitha.paymentordermonolith.common.exception.BusinessException;
import com.akitha.paymentordermonolith.common.exception.ResourceNotFoundException;
import com.akitha.paymentordermonolith.payment.dto.PaymentRequest;
import com.akitha.paymentordermonolith.payment.dto.PaymentResponse;
import com.akitha.paymentordermonolith.payment.entity.Payment;
import com.akitha.paymentordermonolith.payment.entity.PaymentStatus;
import com.akitha.paymentordermonolith.payment.repository.PaymentRepository;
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
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public PaymentResponse initiatePayment(PaymentRequest request) {
        log.info("Initiating payment for order: {}", request.getOrderId());

        String reference = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
                .paymentReference(reference)
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .status(PaymentStatus.INITIATED)
                .build();

        Payment saved = paymentRepository.save(payment);
        log.info("Payment initiated with reference: {}", saved.getPaymentReference());
        return mapToResponse(saved);
    }

    @Override
    public PaymentResponse getPaymentById(Long id) {
        return mapToResponse(findPaymentById(id));
    }

    @Override
    public PaymentResponse getPaymentByReference(String reference) {
        Payment payment = paymentRepository.findByPaymentReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "reference", reference));
        return mapToResponse(payment);
    }

    @Override
    public List<PaymentResponse> getPaymentsByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PaymentResponse confirmPayment(Long id, String transactionId) {
        Payment payment = findPaymentById(id);
        if (payment.getStatus() != PaymentStatus.INITIATED
                && payment.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessException("Payment cannot be confirmed in status: " + payment.getStatus());
        }
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTransactionId(transactionId);
        return mapToResponse(paymentRepository.save(payment));
    }

    @Override
    @Transactional
    public PaymentResponse failPayment(Long id) {
        Payment payment = findPaymentById(id);
        if (payment.getStatus() == PaymentStatus.SUCCESS
                || payment.getStatus() == PaymentStatus.REFUNDED) {
            throw new BusinessException("Payment cannot be failed in status: " + payment.getStatus());
        }
        payment.setStatus(PaymentStatus.FAILED);
        return mapToResponse(paymentRepository.save(payment));
    }

    private Payment findPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id));
    }

    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .paymentReference(payment.getPaymentReference())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .transactionId(payment.getTransactionId())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}

