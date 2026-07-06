package com.microservice.ws.core.dto.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductReservationCancelledEvent {

    private UUID productId;
    private UUID orderId;

}
