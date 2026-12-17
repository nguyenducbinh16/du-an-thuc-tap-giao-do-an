package com.rikkei.authuser.driver;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateDriverStatusRequest {
    @NotNull(message = "Trang thai isOnline khong duoc de trong")
    private Boolean isOnline;

    private BigDecimal latitude;
    private BigDecimal longitude;

    private String vehiclePlate;
    private String vehicleType;
}