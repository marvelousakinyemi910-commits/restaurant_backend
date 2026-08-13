package com.semicolon.restaurant.event;

import com.semicolon.restaurant.entity.OrderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Published to the "order-created" topic whenever a customer places an order.
 * Consumed by the Kitchen Queue service (and, later, Analytics).
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {

    private Long orderId;
    private Long branchId;
    private Long customerId;
    private OrderType orderType;
    private BigDecimal totalAmount;
    private List<ItemSummary> items;
    private LocalDateTime createdAt;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemSummary {
        private Long menuItemId;
        private String menuItemName;
        private Integer quantity;
    }
}
