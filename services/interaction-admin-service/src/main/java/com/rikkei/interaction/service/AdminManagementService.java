package com.rikkei.interaction.service;

import com.rikkei.interaction.client.*;
import org.springframework.stereotype.Service;

@Service
public class AdminManagementService {
    private final AuthUserClient authClient;
    private final RestaurantClient restaurantClient;
    private final OrderPaymentClient orderClient;
    private final DispatchTrackingClient dispatchClient;

    public AdminManagementService(AuthUserClient authClient, RestaurantClient restaurantClient,
                                  OrderPaymentClient orderClient, DispatchTrackingClient dispatchClient) {
        this.authClient = authClient; this.restaurantClient = restaurantClient;
        this.orderClient = orderClient; this.dispatchClient = dispatchClient;
    }

    public Object users() { return authClient.getUsers(); }
    public Object restaurants() { return restaurantClient.getRestaurants(); }
    public Object drivers() { return dispatchClient.getDriversStats(); }
    public Object orders() { return orderClient.getOrders(); }
}