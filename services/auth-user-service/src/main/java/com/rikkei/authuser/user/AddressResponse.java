package com.rikkei.authuser.user;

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
public class AddressResponse {
    private Long id;
    private Long userId;
    private String recipientName;
    private String phone;
    private String address;
    private Boolean isManualAddress;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Boolean isDefault;
    private OffsetDateTime createdAt;
}