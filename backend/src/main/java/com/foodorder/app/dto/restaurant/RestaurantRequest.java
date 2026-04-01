package com.foodorder.app.dto.restaurant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RestaurantRequest {

    @NotBlank(message = "Restaurant name is required")
    @Size(max = 150, message = "Restaurant name must not exceed 150 characters")
    private String name;

    @NotBlank(message = "Restaurant location is required")
    @Size(max = 255, message = "Restaurant location must not exceed 255 characters")
    private String location;

    @NotNull(message = "Owner id is required")
    private Long ownerId;
}
