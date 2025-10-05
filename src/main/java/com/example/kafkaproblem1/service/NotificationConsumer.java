package com.example.kafkaproblem1.service;

import com.example.kafkaproblem1.dto.TransferNotification;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    @KafkaListener(topics = "transfers.notifications", groupId = "notification-service-group")
    public void handleNotification(TransferNotification notification) {
        System.out.println("🔔 NOTIFICATION RECEIVED:");
        System.out.println("   Transfer ID: " + notification.getTransferId());
        System.out.println("   Status: " + notification.getStatus());
        System.out.println("   Message: " + notification.getMessage());
        System.out.println("   Timestamp: " + notification.getTimestamp());

        if ("SUCCESS".equals(notification.getStatus())) {
            System.out.println("   📧 Sending success email to customer...");
        } else {
            System.out.println("   🚨 Alerting support team about failed transfer...");
        }
    }
}
