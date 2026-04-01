package com.foodorder.app.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlaceOrderRequest {

    @NotNull(message = "Restaurant id is required")
    private Long restaurantId;

    @Valid
    @NotEmpty(message = "Order items are required")
    private List<OrderItemRequest> items;
}
