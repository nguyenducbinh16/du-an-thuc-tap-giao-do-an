package com.rikkei.interaction.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.Map;

@Component
public class DispatchTrackingClient {
    private final RestClient client;
    public DispatchTrackingClient(@Qualifier("dispatchTrackingRestClient") RestClient client) { this.client = client; }
    public Map<?, ?> getDriversStats() { return client.get().uri("/api/v1/tracking/drivers/stats").retrieve().body(Map.class); }
}