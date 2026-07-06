package com.microservice.ws.paymentservice.service.handler;

import com.microservice.ws.core.dto.Payment;
import com.microservice.ws.core.dto.commands.ProcessPaymentCommand;
import com.microservice.ws.core.dto.events.PaymentFailedEvent;
import com.microservice.ws.core.dto.events.PaymentProcessedEvent;
import com.microservice.ws.core.exceptions.CreditCardProcessorUnavailableException;
import com.microservice.ws.paymentservice.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@KafkaListener(topics = "${payments.command.topic.name}")
public class PaymentsCommandHandler {

    private final  Logger LOGGER = LoggerFactory.getLogger(this.getClass());

    private final PaymentService paymentService;



    private final  String paymentEventTopic;

    private final KafkaTemplate<String, Object> template;

    public PaymentsCommandHandler(PaymentService paymentService, @Value("${payments.events.topic.name}") String paymentEventTopic, KafkaTemplate<String, Object> template) {
        this.paymentService = paymentService;
        this.paymentEventTopic = paymentEventTopic;
        this.template = template;
    }

    @KafkaHandler
    public void handlePaymentCommand(@Payload ProcessPaymentCommand processPaymentCommand){
        try {
            Payment payment = new Payment(processPaymentCommand.getOrderId(),
                    processPaymentCommand.getProductId(),
                    processPaymentCommand.getProductprice(),
                    processPaymentCommand.getProductQuntity());

            Payment processPayment = paymentService.process(payment);
            PaymentProcessedEvent paymentProcessedEvent = new PaymentProcessedEvent(processPayment.getOrderId(),
                    processPayment.getId());
            template.send(paymentEventTopic,paymentProcessedEvent);
        } catch (CreditCardProcessorUnavailableException e) {
            LOGGER.error(e.getLocalizedMessage());
            PaymentFailedEvent failedEvent = new PaymentFailedEvent(processPaymentCommand.getOrderId(),
                    processPaymentCommand.getProductId(),
                    processPaymentCommand.getProductQuntity());
            template.send(paymentEventTopic,failedEvent);
        }

    }


}
