package com.semicolon.restaurant.event;

public final class KafkaTopics {

    public static final String ORDER_CREATED = "order-created";
    public static final String ORDER_STATUS_UPDATED = "order-status-updated";

    private KafkaTopics() {
    }
}
