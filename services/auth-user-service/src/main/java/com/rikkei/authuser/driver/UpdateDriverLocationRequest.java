package com.rikkei.authuser.driver;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateDriverLocationRequest {
    @NotNull(message = "Vi do (latitude) khong duoc de trong")
    private BigDecimal latitude;

    @NotNull(message = "Kinh do (longitude) khong duoc de trong")
    private BigDecimal longitude;
}