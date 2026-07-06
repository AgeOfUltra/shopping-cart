package com.microservice.ws.orderservice.dto;


import com.microservice.ws.core.types.OrderStatus;
import lombok.Data;

import java.sql.Timestamp;
import java.util.UUID;

@Data
public class OrderHistoryResponse {
    private UUID id;
    private UUID orderId;
    private OrderStatus status;
    private Timestamp createdAt;

}
