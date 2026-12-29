package com.rikkei.interaction.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;

@Component
public class RestaurantClient {
    private final RestClient client;
    public RestaurantClient(@Qualifier("restaurantRestClient") RestClient client) { this.client = client; }
    public List<?> getRestaurants() { return client.get().uri("/api/v1/restaurants").retrieve().body(List.class); }
    public Map<?, ?> getSummary() { return client.get().uri("/api/v1/restaurants/summary").retrieve().body(Map.class); }
}