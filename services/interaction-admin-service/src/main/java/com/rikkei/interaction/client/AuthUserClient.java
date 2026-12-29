package com.rikkei.interaction.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;

@Component
public class AuthUserClient {
    private final RestClient client;
    public AuthUserClient(@Qualifier("authUserRestClient") RestClient client) { this.client = client; }
    public List<?> getUsers() { return client.get().uri("/api/v1/users").retrieve().body(List.class); }
    public Map<?, ?> getSummary() { return client.get().uri("/api/v1/users/summary").retrieve().body(Map.class); }
}