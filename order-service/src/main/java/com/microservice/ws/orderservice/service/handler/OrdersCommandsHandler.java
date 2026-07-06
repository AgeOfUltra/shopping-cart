package com.microservice.ws.orderservice.service.handler;

import com.microservice.ws.core.dto.commands.ApproveOrderCommand;
import com.microservice.ws.core.dto.commands.RejectOrderCommand;
import com.microservice.ws.core.dto.events.OrderApprovedEvent;
import com.microservice.ws.orderservice.service.OrderService;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = "${orders.command.topic.name}")
public class OrdersCommandsHandler {

    private final OrderService orderService;

    private final  KafkaTemplate<String,Object> template;

    public OrdersCommandsHandler(OrderService orderService, KafkaTemplate<String, Object> template) {
        this.orderService = orderService;
        this.template = template;
    }

    @KafkaHandler
    public void handleApproveCommand(@Payload ApproveOrderCommand approveOrder){
        orderService.approveOrder(approveOrder.getOrderId());

    }

    @KafkaHandler
    public void handleRejectedOrder(@Payload RejectOrderCommand rejectOrderCommand){
        orderService.rejectOrder(rejectOrderCommand.getOrderId());
    }
}
