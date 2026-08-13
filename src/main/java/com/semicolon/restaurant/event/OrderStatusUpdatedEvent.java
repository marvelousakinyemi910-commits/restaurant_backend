package com.semicolon.restaurant.event;

import com.semicolon.restaurant.entity.OrderStatus;
import com.semicolon.restaurant.entity.OrderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Published to the "order-status-updated" topic whenever kitchen staff move an
 * order through its lifecycle. Consumed by Notification and Analytics services.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusUpdatedEvent {

    private Long orderId;
    private Long branchId;
    private Long customerId;
    private OrderType orderType;
    private OrderStatus previousStatus;
    private OrderStatus newStatus;
    private String updatedBy;
    private LocalDateTime timestamp;
}
