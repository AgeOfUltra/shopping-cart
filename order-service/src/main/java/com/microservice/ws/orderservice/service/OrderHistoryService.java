package com.microservice.ws.orderservice.service;

import com.microservice.ws.core.types.OrderStatus;
import com.microservice.ws.orderservice.dto.OrderHistory;

import java.util.List;
import java.util.UUID;

public interface OrderHistoryService {
    void add(UUID orderId, OrderStatus orderStatus);

    List<OrderHistory> findByOrderId(UUID orderId);
}
