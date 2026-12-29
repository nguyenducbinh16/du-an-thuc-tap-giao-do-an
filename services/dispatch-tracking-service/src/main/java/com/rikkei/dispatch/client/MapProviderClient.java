package com.rikkei.dispatch.client;

import com.rikkei.dispatch.util.DistanceCalculator;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class MapProviderClient {
    public BigDecimal distanceKm(BigDecimal lat1, BigDecimal lng1, BigDecimal lat2, BigDecimal lng2) {
        double km = DistanceCalculator.haversineKm(
                lat1.doubleValue(), lng1.doubleValue(), lat2.doubleValue(), lng2.doubleValue()
        );
        return BigDecimal.valueOf(km).setScale(3, RoundingMode.HALF_UP);
    }
}