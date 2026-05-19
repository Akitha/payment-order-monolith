package com.akitha.paymentordermonolith.notification.service;

import com.akitha.paymentordermonolith.notification.dto.NotificationEvent;
import com.akitha.paymentordermonolith.notification.entity.Notification;
import com.akitha.paymentordermonolith.notification.entity.NotificationType;
import com.akitha.paymentordermonolith.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Override
    @Transactional
    public void send(NotificationEvent event) {
        log.info("Sending notification [{}] to: {}", event.getType(), event.getRecipientEmail());

        // TODO: Integrate with an email/SMS provider (e.g., JavaMailSender, Twilio)
        // For now we persist the notification as an audit record and log it.

        Notification notification = Notification.builder()
                .recipientEmail(event.getRecipientEmail())
                .type(event.getType())
                .subject(event.getSubject())
                .body(event.getBody())
                .orderId(event.getOrderId())
                .paymentId(event.getPaymentId())
                .sent(true)
                .sentAt(LocalDateTime.now())
                .build();

        notificationRepository.save(notification);
        log.info("Notification persisted with id: {}", notification.getId());
    }

    @Override
    @Transactional
    public void notifyOrderCreated(String recipientEmail, Long orderId, String orderReference) {
        NotificationEvent event = NotificationEvent.builder()
                .recipientEmail(recipientEmail)
                .type(NotificationType.ORDER_CREATED)
                .subject("Your order has been placed — " + orderReference)
                .body("Thank you! Your order " + orderReference + " has been received and is being processed.")
                .orderId(orderId)
                .build();
        send(event);
    }

    @Override
    @Transactional
    public void notifyPaymentSuccess(String recipientEmail, Long orderId,
                                     Long paymentId, String paymentReference) {
        NotificationEvent event = NotificationEvent.builder()
                .recipientEmail(recipientEmail)
                .type(NotificationType.PAYMENT_SUCCESS)
                .subject("Payment confirmed — " + paymentReference)
                .body("Your payment " + paymentReference + " has been successfully processed.")
                .orderId(orderId)
                .paymentId(paymentId)
                .build();
        send(event);
    }

    @Override
    @Transactional
    public void notifyPaymentFailed(String recipientEmail, Long orderId, Long paymentId) {
        NotificationEvent event = NotificationEvent.builder()
                .recipientEmail(recipientEmail)
                .type(NotificationType.PAYMENT_FAILED)
                .subject("Payment failed for order #" + orderId)
                .body("We were unable to process your payment. Please retry or use a different payment method.")
                .orderId(orderId)
                .paymentId(paymentId)
                .build();
        send(event);
    }
}

