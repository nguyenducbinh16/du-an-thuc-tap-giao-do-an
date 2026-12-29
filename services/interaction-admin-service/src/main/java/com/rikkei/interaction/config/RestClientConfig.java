package com.rikkei.interaction.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient authUserRestClient(@Value("${app.clients.auth-user-url}") String url) {
        return RestClient.builder().baseUrl(url).build();
    }

    @Bean
    public RestClient restaurantRestClient(@Value("${app.clients.restaurant-url}") String url) {
        return RestClient.builder().baseUrl(url).build();
    }

    @Bean
    public RestClient orderPaymentRestClient(@Value("${app.clients.order-payment-url}") String url) {
        return RestClient.builder().baseUrl(url).build();
    }

    @Bean
    public RestClient dispatchTrackingRestClient(@Value("${app.clients.dispatch-tracking-url}") String url) {
        return RestClient.builder().baseUrl(url).build();
    }
}