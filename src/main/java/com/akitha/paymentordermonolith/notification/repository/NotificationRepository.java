package com.akitha.paymentordermonolith.notification.repository;

import com.akitha.paymentordermonolith.notification.entity.Notification;
import com.akitha.paymentordermonolith.notification.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientEmail(String recipientEmail);

    List<Notification> findByOrderId(Long orderId);

    List<Notification> findByType(NotificationType type);

    List<Notification> findBySentFalse();
}

