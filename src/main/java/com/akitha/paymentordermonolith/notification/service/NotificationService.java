package com.akitha.paymentordermonolith.notification.service;

import com.akitha.paymentordermonolith.notification.dto.NotificationEvent;

public interface NotificationService {

    /**
     * Persists and dispatches a notification based on the given event.
     */
    void send(NotificationEvent event);

    /**
     * Convenience method for order-related notifications.
     */
    void notifyOrderCreated(String recipientEmail, Long orderId, String orderReference);

    /**
     * Convenience method for payment-related notifications.
     */
    void notifyPaymentSuccess(String recipientEmail, Long orderId, Long paymentId,
                              String paymentReference);

    void notifyPaymentFailed(String recipientEmail, Long orderId, Long paymentId);
}

