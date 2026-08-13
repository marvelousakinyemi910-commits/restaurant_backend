package com.semicolon.restaurant.messaging;

import com.semicolon.restaurant.event.KafkaTopics;
import com.semicolon.restaurant.event.OrderStatusUpdatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Stands in for the Notification service described in the PRD (push/email/SMS).
 * Logs a simulated notification for now - swap the log line for a real
 * push/email/SMS provider call once that integration exists.
 */
@Component
@Slf4j
public class NotificationConsumer {

    @KafkaListener(topics = KafkaTopics.ORDER_STATUS_UPDATED, groupId = "notification-service")
    public void onOrderStatusUpdated(OrderStatusUpdatedEvent event) {
        log.info("[Notification] Customer {}: order #{} is now {} (was {})",
                event.getCustomerId(), event.getOrderId(), event.getNewStatus(), event.getPreviousStatus());
    }
}
