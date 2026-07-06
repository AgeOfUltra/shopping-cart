package com.microservice.ws.productservice.service.handler;

import com.microservice.ws.core.dto.Product;
import com.microservice.ws.core.dto.commands.CancelProductReservationCommand;
import com.microservice.ws.core.dto.commands.ReserveProductCommand;
import com.microservice.ws.core.dto.events.ProductReservationCancelledEvent;
import com.microservice.ws.core.dto.events.ProductReservationFailedEvent;
import com.microservice.ws.core.dto.events.ProductReservedEvent;
import com.microservice.ws.productservice.service.ProductService;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;


@Component
@KafkaListener(topics = "${products.commands.topic.name}")
public class ProductCommandHandler {

    private final ProductService productService;

    private final KafkaTemplate<String, Object> template;

    private  final String productReservedtopic;

    public ProductCommandHandler(ProductService productService, KafkaTemplate<String, Object> template, @Value("${products.reserve.topic.name}") String productReservedtopic) {
        this.productService = productService;
        this.template = template;
        this.productReservedtopic = productReservedtopic;
    }

    private final org.slf4j.Logger LOGGER =  LoggerFactory.getLogger(this.getClass());
    @KafkaHandler
    public void handleCommand(@Payload ReserveProductCommand reserveCommand) {


        try {
            Product desiredProduct = new Product(
                    reserveCommand.getProductId(),
                    reserveCommand.getProductQuantity()

            );
            Product resevedProduct = productService.reserve(desiredProduct, reserveCommand.getOrderId());

            ProductReservedEvent reservedEvent = new ProductReservedEvent(
                    reserveCommand.getProductId(),
                    reserveCommand.getOrderId(),
                    resevedProduct.getPrice(),
                    resevedProduct.getQuantity()
            );

            template.send(productReservedtopic,reservedEvent);
        } catch (Exception e) {
            LOGGER.error(e.getLocalizedMessage());

            ProductReservationFailedEvent failedEvent = new ProductReservationFailedEvent(
                    reserveCommand.getProductId(),reserveCommand.getOrderId(),reserveCommand.getProductQuantity()
            );
            template.send(productReservedtopic,failedEvent);
        }
    }
    @KafkaHandler
    public void handleCancelProductCommand(@Payload CancelProductReservationCommand cancelProductCommand){
        Product productToCancel = new Product(cancelProductCommand.getProductId(),cancelProductCommand.getProductQuantity());
        productService.cancelReservation(productToCancel,cancelProductCommand.getOrderId());

        ProductReservationCancelledEvent productReservationCancelledEvent = new ProductReservationCancelledEvent(cancelProductCommand.getProductId(),
                cancelProductCommand.getOrderId());

        template.send(productReservedtopic,productReservationCancelledEvent);

    }
}
