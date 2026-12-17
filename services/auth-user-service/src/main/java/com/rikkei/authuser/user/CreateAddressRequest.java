package com.rikkei.authuser.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateAddressRequest {
    private String recipientName;
    private String phone;

    @NotBlank(message = "Dia chi khong duoc de trong")
    private String address;

    private Boolean isManualAddress;

    @NotNull(message = "Vi do (latitude) khong duoc de trong")
    private BigDecimal latitude;

    @NotNull(message = "Kinh do (longitude) khong duoc de trong")
    private BigDecimal longitude;

    private Boolean isDefault;
}