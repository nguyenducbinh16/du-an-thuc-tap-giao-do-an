package com.rikkei.authuser.driver;

import com.rikkei.authuser.user.Role;
import com.rikkei.authuser.user.User;
import com.rikkei.authuser.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class DriverService {

    private final UserRepository userRepository;
    private final DriverProfileRepository driverProfileRepository;

    private User requireDriverUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Khong tim thay nguoi dung"));
        if (user.getRole() != Role.DRIVER) {
            throw new RuntimeException("Chi tai khoan co quyen DRIVER moi duoc su dung chuc nang nay");
        }
        return user;
    }

    @Transactional
    public DriverStatusResponse getMyStatus(String email) {
        User user = requireDriverUser(email);
        DriverProfile profile = driverProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> driverProfileRepository.save(DriverProfile.builder()
                        .userId(user.getId())
                        .vehiclePlate("CHUA-CAP-NHAT")
                        .vehicleType("MOTORBIKE")
                        .isOnline(false)
                        .ratingAvg(BigDecimal.ZERO)
                        .completedOrders(0)
                        .cancelledOrders(0)
                        .codHoldingAmount(BigDecimal.ZERO)
                        .build()));
        return toResponse(user, profile);
    }

    @Transactional
    public DriverStatusResponse updateMyStatus(String email, UpdateDriverStatusRequest request) {
        User user = requireDriverUser(email);
        validateCoordinates(request.getLatitude(), request.getLongitude());

        DriverProfile profile = driverProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> DriverProfile.builder()
                        .userId(user.getId())
                        .vehiclePlate("CHUA-CAP-NHAT")
                        .vehicleType("MOTORBIKE")
                        .isOnline(false)
                        .ratingAvg(BigDecimal.ZERO)
                        .completedOrders(0)
                        .cancelledOrders(0)
                        .codHoldingAmount(BigDecimal.ZERO)
                        .build());

        if (request.getVehiclePlate() != null && !request.getVehiclePlate().isBlank()) {
            profile.setVehiclePlate(request.getVehiclePlate().trim());
        }
        if (request.getVehicleType() != null && !request.getVehicleType().isBlank()) {
            profile.setVehicleType(request.getVehicleType().trim());
        }

        profile.setIsOnline(Boolean.TRUE.equals(request.getIsOnline()));

        if (request.getLatitude() != null) {
            profile.setCurrentLat(request.getLatitude());
        }
        if (request.getLongitude() != null) {
            profile.setCurrentLng(request.getLongitude());
        }
        if (request.getLatitude() != null || request.getLongitude() != null) {
            profile.setLastLocationAt(OffsetDateTime.now());
        }

        DriverProfile saved = driverProfileRepository.save(profile);
        return toResponse(user, saved);
    }

    private void validateCoordinates(BigDecimal lat, BigDecimal lng) {
        if (lat != null && (lat.compareTo(BigDecimal.valueOf(-90)) < 0 || lat.compareTo(BigDecimal.valueOf(90)) > 0)) {
            throw new RuntimeException("Vi do (latitude) phai nam trong khoang -90 den 90");
        }
        if (lng != null && (lng.compareTo(BigDecimal.valueOf(-180)) < 0 || lng.compareTo(BigDecimal.valueOf(180)) > 0)) {
            throw new RuntimeException("Kinh do (longitude) phai nam trong khoang -180 den 180");
        }
    }

    private DriverStatusResponse toResponse(User user, DriverProfile p) {
        return DriverStatusResponse.builder()
                .userId(user.getId())
                .fullName(user.getFullName())
                .vehiclePlate(p.getVehiclePlate())
                .vehicleType(p.getVehicleType())
                .isOnline(p.getIsOnline())
                .currentLat(p.getCurrentLat())
                .currentLng(p.getCurrentLng())
                .lastLocationAt(p.getLastLocationAt())
                .ratingAvg(p.getRatingAvg())
                .completedOrders(p.getCompletedOrders())
                .cancelledOrders(p.getCancelledOrders())
                .codHoldingAmount(p.getCodHoldingAmount())
                .build();
    }

    @Transactional
    public DriverStatusResponse updateMyLocation(String email, UpdateDriverLocationRequest request) {
        User user = requireDriverUser(email);
        validateCoordinates(request.getLatitude(), request.getLongitude());

        DriverProfile profile = driverProfileRepository.findByUserId(user.getId())
                .orElseGet(() -> driverProfileRepository.save(DriverProfile.builder()
                        .userId(user.getId())
                        .vehiclePlate("CHUA-CAP-NHAT")
                        .vehicleType("MOTORBIKE")
                        .isOnline(false)
                        .ratingAvg(BigDecimal.ZERO)
                        .completedOrders(0)
                        .cancelledOrders(0)
                        .codHoldingAmount(BigDecimal.ZERO)
                        .build()));

        profile.setCurrentLat(request.getLatitude());
        profile.setCurrentLng(request.getLongitude());
        profile.setLastLocationAt(OffsetDateTime.now());

        return toResponse(user, driverProfileRepository.save(profile));
    }
}