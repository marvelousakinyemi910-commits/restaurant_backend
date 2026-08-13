package com.semicolon.restaurant.messaging;

import com.semicolon.restaurant.event.KafkaTopics;
import com.semicolon.restaurant.event.OrderStatusUpdatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Placeholder for the Analytics service - the PRD lists it as a consumer of
 * order-status-updated (for prep-time / revenue metrics). Real aggregation
 * lands with the Analytics module; this just proves the event reaches a second
 * independent consumer group.
 */
@Component
@Slf4j
public class AnalyticsConsumer {

    @KafkaListener(topics = KafkaTopics.ORDER_STATUS_UPDATED, groupId = "analytics-service")
    public void onOrderStatusUpdated(OrderStatusUpdatedEvent event) {
        log.info("[Analytics] Recording status change for order #{}: {} -> {} at {}",
                event.getOrderId(), event.getPreviousStatus(), event.getNewStatus(), event.getTimestamp());
    }
}
