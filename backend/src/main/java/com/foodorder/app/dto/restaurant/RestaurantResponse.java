package com.foodorder.app.dto.restaurant;

import com.foodorder.app.dto.menu.MenuItemResponse;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponse {

    private Long id;
    private String name;
    private String location;
    private Long ownerId;
    private String ownerName;
    private List<MenuItemResponse> menuItems;
}
