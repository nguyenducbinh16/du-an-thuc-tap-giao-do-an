package com.rikkei.authuser.user;

import com.rikkei.authuser.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> getMe(Authentication authentication) {
        return ApiResponse.ok(userService.getMyProfile(authentication.getName()), "Lay thong tin thanh cong");
    }

    @PutMapping("/me")
    public ApiResponse<UserProfileResponse> updateMe(Authentication authentication,
                                                     @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok(userService.updateMyProfile(authentication.getName(), request), "Cap nhat ho so thanh cong");
    }

    @GetMapping("/me/addresses")
    public ApiResponse<List<AddressResponse>> getMyAddresses(Authentication authentication) {
        return ApiResponse.ok(userService.getMyAddresses(authentication.getName()), "Lay danh sach dia chi thanh cong");
    }

    @PostMapping("/me/addresses")
    public ApiResponse<AddressResponse> createAddress(Authentication authentication,
                                                      @Valid @RequestBody CreateAddressRequest request) {
        return ApiResponse.ok(userService.createAddress(authentication.getName(), request), "Them dia chi thanh cong");
    }

    @DeleteMapping("/me/addresses/{id}")
    public ApiResponse<Void> deleteAddress(Authentication authentication, @PathVariable Long id) {
        userService.deleteAddress(authentication.getName(), id);
        return ApiResponse.ok(null, "Xoa dia chi thanh cong");
    }
}