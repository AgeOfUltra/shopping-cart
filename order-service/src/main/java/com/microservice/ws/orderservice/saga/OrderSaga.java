package com.microservice.ws.orderservice.saga;

import com.microservice.ws.core.dto.commands.*;
import com.microservice.ws.core.dto.events.*;
import com.microservice.ws.core.types.OrderStatus;
import com.microservice.ws.orderservice.service.OrderHistoryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = {"${orders.events.topic.name}",
                        "${products.event.topic.name}",
                    "${payments.events.topic.name}"
                        })
public class OrderSaga {

    private final KafkaTemplate<String, Object> template;

    private final String orderCommandTopicName;


    private final String productCreatedCommand;

    private final  String processPaymentCommandEvent;

    private  final OrderHistoryService orderHistoryService;
    public OrderSaga(KafkaTemplate<String, Object> template, @Value("${orders.command.topic.name}") String orderCommandTopicName, @Value("${products.commands.topic.name}") String productCreatedCommand,
                     @Value("${payments.command.topic.name}") String processPaymentCommandEvent,
                     OrderHistoryService orderHistoryService) {
        this.template = template;
        this.orderCommandTopicName = orderCommandTopicName;
        this.productCreatedCommand = productCreatedCommand;
        this.processPaymentCommandEvent = processPaymentCommandEvent;
        this.orderHistoryService = orderHistoryService;
    }

    @KafkaHandler
    public void handleEvent(@Payload OrderCreatedEvents events) {
        ReserveProductCommand reserveProduct = new ReserveProductCommand(
                events.getProductId(),
                events.getProductQuntity(),
                events.getOrderId()
        );

        template.send(productCreatedCommand,reserveProduct);
        orderHistoryService.add(events.getOrderId(), OrderStatus.CREATED);
    }

    @KafkaHandler
    public void handleProductEvents(@Payload ProductReservedEvent reservedEvent){
        ProcessPaymentCommand processPayment = new ProcessPaymentCommand(
                reservedEvent.getOrderId(),
                reservedEvent.getProductId(),
                reservedEvent.getProductPrice(),
                reservedEvent.getProductQuantity()
        );

        template.send(processPaymentCommandEvent,processPayment);


    }

    @KafkaHandler
    public void handlePaymentEvents(@Payload PaymentProcessedEvent processedEvent){
        ApproveOrderCommand approvedCommand = new ApproveOrderCommand(processedEvent.getOrderId());
        template.send(orderCommandTopicName,approvedCommand);
    }

    @KafkaHandler
    public void handleOrderEvent(@Payload OrderApprovedEvent approvedEvent){
        orderHistoryService.add(approvedEvent.getOrderId(),OrderStatus.APPROVED);
    }

    @KafkaHandler
    public void handlePaymentFailedEvent(@Payload PaymentFailedEvent failedEvent){
        CancelProductReservationCommand cancelCommand = new CancelProductReservationCommand(failedEvent.getProductId(),failedEvent.getOrderId(),
                failedEvent.getProductQuantity());

        template.send(productCreatedCommand,cancelCommand);
    }

    @KafkaHandler
    public void handleSuccessfulProductCancelledEvent(@Payload ProductReservationCancelledEvent productCancelledEvent){
        RejectOrderCommand rejectOrderCommand = new RejectOrderCommand(productCancelledEvent.getOrderId());
        template.send(orderCommandTopicName,rejectOrderCommand);
        orderHistoryService.add(productCancelledEvent.getOrderId(),OrderStatus.REJECTED);
    }
}
