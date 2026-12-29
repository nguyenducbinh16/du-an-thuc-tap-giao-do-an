package com.rikkei.dispatch.dto.response;

import java.math.BigDecimal;

public record RouteResponse(
        Long orderId,
        BigDecimal driverToRestaurantKm,
        BigDecimal restaurantToCustomerKm,
        BigDecimal totalKm,
        int etaToRestaurantMinutes,
        int etaToCustomerMinutes,
        int totalEtaMinutes
) {}