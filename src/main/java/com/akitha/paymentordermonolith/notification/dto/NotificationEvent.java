package com.akitha.paymentordermonolith.notification.dto;

import com.akitha.paymentordermonolith.notification.entity.NotificationType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NotificationEvent {

    private String recipientEmail;
    private NotificationType type;
    private String subject;
    private String body;

    /** Optional — links notification to an order. */
    private Long orderId;

    /** Optional — links notification to a payment. */
    private Long paymentId;
}

