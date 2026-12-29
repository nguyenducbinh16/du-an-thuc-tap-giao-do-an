package com.rikkei.dispatch.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OrderPaymentClient {
    private final RestClient client;
    public OrderPaymentClient(RestClient.Builder builder, @Value("${app.clients.order-payment-url}") String url) {
        this.client = builder.baseUrl(url).build();
    }
    public boolean isServiceReachable() {
        try { client.get().uri("/api/v1/health").retrieve().toBodilessEntity(); return true; }
        catch (Exception e) { return false; }
    }
}