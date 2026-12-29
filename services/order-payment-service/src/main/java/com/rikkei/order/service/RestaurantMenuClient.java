package com.rikkei.order.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
public class RestaurantMenuClient {

    private static final Logger log = LoggerFactory.getLogger(RestaurantMenuClient.class);

    private final RestClient restClient;
    private final boolean strictPriceCheck;

    public RestaurantMenuClient(
            @Value("${app.services.restaurant-url:http://localhost:8082}") String restaurantUrl,
            @Value("${app.order.strict-menu-price-check:false}") boolean strictPriceCheck
    ) {
        this.restClient = RestClient.builder().baseUrl(restaurantUrl).build();
        this.strictPriceCheck = strictPriceCheck;
    }

    public record VerifiedMenuItem(Long productId, String name, BigDecimal price) {}

    @SuppressWarnings("unchecked")
    public VerifiedMenuItem verifyItem(Long restaurantId, Long productId, String fallbackName, BigDecimal fallbackPrice) {
        try {
            Map<String, Object> body = restClient.get()
                    .uri("/api/v1/restaurants/{restaurantId}/menu-items", restaurantId)
                    .retrieve()
                    .body(Map.class);
            if (body != null && body.get("data") instanceof List<?> list) {
                for (Object raw : list) {
                    if (raw instanceof Map<?, ?> m) {
                        Object idObj = m.get("id");
                        if (idObj != null && Long.parseLong(String.valueOf(idObj)) == productId) {
                            String name = m.get("name") != null ? String.valueOf(m.get("name")) : fallbackName;
                            BigDecimal price = m.get("price") != null
                                    ? new BigDecimal(String.valueOf(m.get("price")))
                                    : fallbackPrice;
                            return new VerifiedMenuItem(productId, name, price);
                        }
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("Could not verify menu item {} from restaurant-service: {}", productId, ex.getMessage());
        }

        if (strictPriceCheck) {
            throw new IllegalStateException("Không thể xác thực giá món #" + productId + " từ restaurant-service");
        }
        if (fallbackPrice == null || fallbackPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Giá món #" + productId + " không hợp lệ");
        }
        return new VerifiedMenuItem(productId, fallbackName, fallbackPrice);
    }
}