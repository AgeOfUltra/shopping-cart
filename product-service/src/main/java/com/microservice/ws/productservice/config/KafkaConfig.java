package com.microservice.ws.productservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
public class KafkaConfig {

    private final String productReserve;
    private static final Integer TOPIC_PARTITIONS =3;
    private static final Integer TOPIC_IN_SYNC_REPLICA=3;

    public KafkaConfig(@Value("${products.reserve.topic.name}") String productReserve) {
        this.productReserve = productReserve;
    }

    @Bean
    KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    NewTopic createProductReserve(){
        return TopicBuilder.name(productReserve)
                .partitions(TOPIC_PARTITIONS)
                .replicas(TOPIC_IN_SYNC_REPLICA)
                .build();
    }
}
