package com.semicolon.restaurant.config;

import com.semicolon.restaurant.event.KafkaTopics;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    // 3 partitions so events for different branches can be processed in parallel;
    // events are keyed by branchId so all events for one branch stay in order.
    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(KafkaTopics.ORDER_CREATED)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderStatusUpdatedTopic() {
        return TopicBuilder.name(KafkaTopics.ORDER_STATUS_UPDATED)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
