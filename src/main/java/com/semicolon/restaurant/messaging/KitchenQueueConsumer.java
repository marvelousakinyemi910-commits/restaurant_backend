package com.semicolon.restaurant.messaging;

import com.semicolon.restaurant.event.KafkaTopics;
import com.semicolon.restaurant.event.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Stands in for the Kitchen Queue service described in the PRD. In this stage
 * it just logs the order landing in the queue - the real "GET /api/kitchen/queue"
 * read model is a later addition once the Kitchen module is built.
 */
@Component
@Slf4j
public class KitchenQueueConsumer {

    @KafkaListener(topics = KafkaTopics.ORDER_CREATED, groupId = "kitchen-queue-service")
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("[Kitchen Queue] New order #{} added to branch {} queue - {} item(s), total {}",
                event.getOrderId(), event.getBranchId(), event.getItems().size(), event.getTotalAmount());
    }
}
