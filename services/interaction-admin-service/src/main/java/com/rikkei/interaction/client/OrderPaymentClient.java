package com.rikkei.interaction.client;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;

@Component
public class OrderPaymentClient {

    private final RestClient client;

    public OrderPaymentClient(@Qualifier("orderPaymentRestClient") RestClient client) {
        this.client = client;
    }

    private RestClient.RequestHeadersSpec<?> applyAuthHeaders(RestClient.RequestHeadersSpec<?> spec) {
        var attrs = RequestContextHolder.getRequestAttributes();
        if (!(attrs instanceof ServletRequestAttributes servletAttrs)) {
            return spec;
        }
        HttpServletRequest request = servletAttrs.getRequest();

        String auth = request.getHeader("Authorization");
        if (auth != null && !auth.isBlank()) {
            spec = spec.header("Authorization", auth);
        }

        String userId = request.getHeader("X-User-Id");
        if (userId != null && !userId.isBlank()) {
            spec = spec.header("X-User-Id", userId);
        }

        String userRole = request.getHeader("X-User-Role");
        if (userRole != null && !userRole.isBlank()) {
            spec = spec.header("X-User-Role", userRole);
        }
        return spec;
    }

    public Map<?, ?> getOrder(Long orderId) {
        return applyAuthHeaders(client.get().uri("/api/v1/orders/{id}", orderId))
                .retrieve()
                .body(Map.class);
    }

    public List<?> getOrders() {
        return applyAuthHeaders(client.get().uri("/api/v1/orders"))
                .retrieve()
                .body(List.class);
    }

    public Map<?, ?> getRevenueStats(String period) {
        return applyAuthHeaders(client.get().uri("/api/v1/payments/stats?period={p}", period))
                .retrieve()
                .body(Map.class);
    }
}
