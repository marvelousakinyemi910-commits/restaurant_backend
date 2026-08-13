package com.semicolon.restaurant.entity;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum OrderStatus {
    RECEIVED,
    PREPARING,
    READY,
    PICKED_UP,   // terminal state for DELIVERY orders
    SERVED;      // terminal state for DINE_IN orders

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(OrderStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(RECEIVED, EnumSet.of(PREPARING));
        ALLOWED_TRANSITIONS.put(PREPARING, EnumSet.of(READY));
        ALLOWED_TRANSITIONS.put(READY, EnumSet.of(PICKED_UP, SERVED));
        ALLOWED_TRANSITIONS.put(PICKED_UP, EnumSet.noneOf(OrderStatus.class));
        ALLOWED_TRANSITIONS.put(SERVED, EnumSet.noneOf(OrderStatus.class));
    }

    /**
     * Validates a status transition against both the general lifecycle
     * (RECEIVED -> PREPARING -> READY -> ...) and the order type branch
     * at the READY step (DELIVERY -> PICKED_UP, DINE_IN -> SERVED).
     */
    public boolean canTransitionTo(OrderStatus target, OrderType orderType) {
        if (!ALLOWED_TRANSITIONS.get(this).contains(target)) {
            return false;
        }
        if (this == READY) {
            if (orderType == OrderType.DELIVERY && target != PICKED_UP) {
                return false;
            }
            if (orderType == OrderType.DINE_IN && target != SERVED) {
                return false;
            }
        }
        return true;
    }
}
