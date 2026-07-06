package com.microservice.ws.orderservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;


@Configuration
public class KafkaConfig {

    @Value("${orders.events.topic.name}")
    private String orderEventsTopic;

    @Value("${products.commands.topic.name}")
    private String productCommandTopic;

    @Value("${payments.command.topic.name}")
    private String paymentCommandTopic;

    @Value("${orders.command.topic.name}")
    private String orderCommandTopicName;

    private final static  Integer TOPIC_REPLICATION_FACTOR = 3;
    private final static  Integer TOPIC_PARTITION_= 3;

    @Bean
    KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    NewTopic createOrderEventTopic(){
        return TopicBuilder.name(orderEventsTopic)
                .partitions(TOPIC_PARTITION_)
                .replicas(TOPIC_REPLICATION_FACTOR)
                .build();
    }
    @Bean
    NewTopic createProductCommandTopic(){
        return TopicBuilder.name(productCommandTopic)
                .partitions(TOPIC_PARTITION_)
                .replicas(TOPIC_REPLICATION_FACTOR)
                .build();
    }

    @Bean
    NewTopic createPaymentCommandTopic(){
        return TopicBuilder.name(paymentCommandTopic)
                .partitions(TOPIC_PARTITION_)
                .replicas(TOPIC_REPLICATION_FACTOR)
                .build();
    }

    @Bean
    NewTopic createOrderCommandTopic(){
        return TopicBuilder.name(productCommandTopic)
                .partitions(TOPIC_PARTITION_)
                .replicas(TOPIC_REPLICATION_FACTOR)
                .build();
    }

}
