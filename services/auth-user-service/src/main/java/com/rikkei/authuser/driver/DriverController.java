package com.rikkei.authuser.driver;

import com.rikkei.authuser.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/drivers/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DRIVER')")
public class DriverController {

    private final DriverService driverService;

    @GetMapping("/status")
    public ApiResponse<DriverStatusResponse> getStatus(Authentication authentication) {
        return ApiResponse.ok(driverService.getMyStatus(authentication.getName()), "Lay trang thai tai xe thanh cong");
    }

    @PutMapping("/status")
    public ApiResponse<DriverStatusResponse> updateStatus(Authentication authentication,
                                                          @Valid @RequestBody UpdateDriverStatusRequest request) {
        return ApiResponse.ok(driverService.updateMyStatus(authentication.getName(), request), "Cap nhat trang thai tai xe thanh cong");
    }

    @PatchMapping("/location")
    public ApiResponse<DriverStatusResponse> updateLocation(Authentication authentication,
                                                            @Valid @RequestBody UpdateDriverLocationRequest request) {
        return ApiResponse.ok(driverService.updateMyLocation(authentication.getName(), request), "Cap nhat vi tri tai xe thanh cong");
    }
}