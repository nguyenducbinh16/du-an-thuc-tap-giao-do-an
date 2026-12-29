package com.rikkei.dispatch.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class EtaService {
    private final double avgSpeedKmh;
    public EtaService(@Value("${app.dispatch.avg-speed-kmh:25.0}") double avgSpeedKmh) {
        this.avgSpeedKmh = avgSpeedKmh;
    }
    public int estimateMinutes(BigDecimal distanceKm) {
        double km = distanceKm != null ? distanceKm.doubleValue() : 0.0;
        return Math.max(1, (int) Math.ceil((km / avgSpeedKmh) * 60.0) + 2);
    }
}