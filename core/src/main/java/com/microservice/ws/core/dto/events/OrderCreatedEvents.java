package com.microservice.ws.core.dto.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvents {

    private UUID orderId;
    private UUID customerId;
    private UUID  productId;
    private Integer productQuntity;

}
