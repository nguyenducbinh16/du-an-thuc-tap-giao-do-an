package com.rikkei.authuser.driver;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "driver_profiles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverProfile {

    @Id
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "vehicle_plate", nullable = false)
    private String vehiclePlate;

    @Column(name = "vehicle_type", nullable = false)
    private String vehicleType;

    @Column(name = "is_online", nullable = false)
    private Boolean isOnline;

    @Column(name = "current_lat")
    private BigDecimal currentLat;

    @Column(name = "current_lng")
    private BigDecimal currentLng;

    @Column(name = "last_location_at")
    private OffsetDateTime lastLocationAt;

    @Column(name = "rating_avg", nullable = false)
    private BigDecimal ratingAvg;

    @Column(name = "completed_orders", nullable = false)
    private Integer completedOrders;

    @Column(name = "cancelled_orders", nullable = false)
    private Integer cancelledOrders;

    @Column(name = "cod_holding_amount", nullable = false)
    private BigDecimal codHoldingAmount;
}