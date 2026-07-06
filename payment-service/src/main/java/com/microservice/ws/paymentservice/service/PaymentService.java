package com.microservice.ws.paymentservice.service;


import com.microservice.ws.core.dto.Payment;

import java.util.List;

public interface PaymentService {
    List<Payment> findAll();

    Payment process(Payment payment);
}
