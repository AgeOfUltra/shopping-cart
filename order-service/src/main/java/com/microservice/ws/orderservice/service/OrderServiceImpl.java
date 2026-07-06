package com.microservice.ws.orderservice.service;


import com.microservice.ws.core.dto.Order;
import com.microservice.ws.core.dto.events.OrderApprovedEvent;
import com.microservice.ws.core.dto.events.OrderCreatedEvents;
import com.microservice.ws.core.types.OrderStatus;
import com.microservice.ws.orderservice.dao.jpa.entity.OrderEntity;
import com.microservice.ws.orderservice.dao.jpa.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final OrderRepository orderRepository;


    private final String topic_name;

    public OrderServiceImpl(KafkaTemplate<String, Object> kafkaTemplate, OrderRepository orderRepository,
                            @Value("${orders.events.topic.name}")String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.orderRepository = orderRepository;
        topic_name = topicName;
    }

    @Override
    public Order placeOrder(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setCustomerId(order.getCustomerId());
        entity.setProductId(order.getProductId());
        entity.setProductQuantity(order.getProductQuantity());
        entity.setStatus(OrderStatus.CREATED);
        orderRepository.save(entity);

        OrderCreatedEvents placedOrder = new OrderCreatedEvents(
                entity.getId(),
                entity.getCustomerId(),
                entity.getProductId(),
                entity.getProductQuantity()

        );

        kafkaTemplate.send(topic_name,placedOrder);


        return new Order(
                entity.getId(),
                entity.getCustomerId(),
                entity.getProductId(),
                entity.getProductQuantity(),
                entity.getStatus());
    }

    @Override
    public void approveOrder(UUID orderId) {
        OrderEntity entity = orderRepository.findById(orderId).orElse(null);
        Assert.notNull(entity,"No order found with id "+orderId+ " in the database table");
        entity.setStatus(OrderStatus.APPROVED);
        orderRepository.save(entity);
        OrderApprovedEvent approvedEvent = new OrderApprovedEvent(orderId);
        kafkaTemplate.send(topic_name,approvedEvent);
    }

    @Override
    public void rejectOrder(UUID orderId) {
        OrderEntity orderEntity = orderRepository.findById(orderId).orElse(null);
        Assert.notNull(orderEntity,"No order found with id "+orderId);
        orderEntity.setStatus(OrderStatus.REJECTED);
        orderRepository.save(orderEntity);
    }

}
