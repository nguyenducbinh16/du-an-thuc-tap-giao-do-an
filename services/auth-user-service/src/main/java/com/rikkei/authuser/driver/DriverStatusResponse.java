package com.rikkei.authuser.driver;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverStatusResponse {
    private Long userId;
    private String fullName;
    private String vehiclePlate;
    private String vehicleType;
    private Boolean isOnline;
    private BigDecimal currentLat;
    private BigDecimal currentLng;
    private OffsetDateTime lastLocationAt;
    private BigDecimal ratingAvg;
    private Integer completedOrders;
    private Integer cancelledOrders;
    private BigDecimal codHoldingAmount;
}