package com.semicolon.restaurant.messaging;

import com.semicolon.restaurant.entity.Order;
import com.semicolon.restaurant.entity.OrderItem;
import com.semicolon.restaurant.entity.OrderStatusUpdate;
import com.semicolon.restaurant.event.KafkaTopics;
import com.semicolon.restaurant.event.OrderCreatedEvent;
import com.semicolon.restaurant.event.OrderStatusUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Keyed by branchId so all events for a branch land on the same partition and
     * are processed in order by the kitchen queue consumer.
     */
    public void publishOrderCreated(Order order) {
        List<OrderCreatedEvent.ItemSummary> items = order.getItems().stream()
                .map(this::toItemSummary)
                .toList();

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(order.getId())
                .branchId(order.getBranch().getId())
                .customerId(order.getCustomerId())
                .orderType(order.getOrderType())
                .totalAmount(order.getTotalAmount())
                .items(items)
                .createdAt(order.getCreatedAt())
                .build();

        String key = String.valueOf(order.getBranch().getId());
        kafkaTemplate.send(KafkaTopics.ORDER_CREATED, key, event);
        log.info("Published order-created event for order {} (branch {})", order.getId(), order.getBranch().getId());
    }

    public void publishOrderStatusUpdated(Order order, OrderStatusUpdate update) {
        OrderStatusUpdatedEvent event = OrderStatusUpdatedEvent.builder()
                .orderId(order.getId())
                .branchId(order.getBranch().getId())
                .customerId(order.getCustomerId())
                .orderType(order.getOrderType())
                .previousStatus(update.getPreviousStatus())
                .newStatus(update.getNewStatus())
                .updatedBy(update.getUpdatedBy())
                .timestamp(update.getTimestamp())
                .build();

        String key = String.valueOf(order.getBranch().getId());
        kafkaTemplate.send(KafkaTopics.ORDER_STATUS_UPDATED, key, event);
        log.info("Published order-status-updated event for order {} ({} -> {})",
                order.getId(), update.getPreviousStatus(), update.getNewStatus());
    }

    private OrderCreatedEvent.ItemSummary toItemSummary(OrderItem item) {
        return OrderCreatedEvent.ItemSummary.builder()
                .menuItemId(item.getMenuItem().getId())
                .menuItemName(item.getMenuItem().getName())
                .quantity(item.getQuantity())
                .build();
    }
}
