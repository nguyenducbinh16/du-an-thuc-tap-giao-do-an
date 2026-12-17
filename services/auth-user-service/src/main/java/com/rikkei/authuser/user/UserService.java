package com.rikkei.authuser.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserAddressRepository userAddressRepository;

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Khong tim thay nguoi dung"));
    }

    public UserProfileResponse getMyProfile(String email) {
        return toProfileResponse(getUserByEmail(email));
    }

    @Transactional
    public UserProfileResponse updateMyProfile(String email, UpdateProfileRequest request) {
        User user = getUserByEmail(email);
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone().trim());
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl().trim());
        }
        user.setUpdatedAt(OffsetDateTime.now());
        return toProfileResponse(userRepository.save(user));
    }

    public List<AddressResponse> getMyAddresses(String email) {
        User user = getUserByEmail(email);
        return userAddressRepository.findByUserIdOrderByIsDefaultDescIdDesc(user.getId())
                .stream()
                .map(addr -> toAddressResponse(addr, null))
                .toList();
    }

    @Transactional
    public AddressResponse createAddress(String email, CreateAddressRequest request) {
        User user = getUserByEmail(email);
        validateCoordinates(request.getLatitude(), request.getLongitude());

        String recipient = (request.getRecipientName() != null && !request.getRecipientName().isBlank())
                ? request.getRecipientName().trim()
                : user.getFullName();

        String phone = (request.getPhone() != null && !request.getPhone().isBlank())
                ? request.getPhone().trim()
                : user.getPhone();

        boolean setDefault = Boolean.TRUE.equals(request.getIsDefault());
        if (setDefault) {
            List<UserAddress> existing = userAddressRepository.findByUserIdOrderByIsDefaultDescIdDesc(user.getId());
            for (UserAddress addr : existing) {
                addr.setIsDefault(false);
            }
            userAddressRepository.saveAll(existing);
        }

        UserAddress saved = userAddressRepository.save(UserAddress.builder()
                .userId(user.getId())
                .recipientName(recipient)
                .phone(phone)
                .address(request.getAddress().trim())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isDefault(setDefault)
                .createdAt(OffsetDateTime.now())
                .build());

        return toAddressResponse(saved, Boolean.TRUE.equals(request.getIsManualAddress()));
    }

    @Transactional
    public void deleteAddress(String email, Long addressId) {
        User user = getUserByEmail(email);
        UserAddress addr = userAddressRepository.findByIdAndUserId(addressId, user.getId())
                .orElseThrow(() -> new RuntimeException("Khong tim thay dia chi hoac ban khong co quyen xoa"));
        userAddressRepository.delete(addr);
    }

    private void validateCoordinates(BigDecimal lat, BigDecimal lng) {
        if (lat.compareTo(BigDecimal.valueOf(-90)) < 0 || lat.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new RuntimeException("Vi do (latitude) phai nam trong khoang -90 den 90");
        }
        if (lng.compareTo(BigDecimal.valueOf(-180)) < 0 || lng.compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new RuntimeException("Kinh do (longitude) phai nam trong khoang -180 den 180");
        }
    }

    private UserProfileResponse toProfileResponse(User u) {
        return UserProfileResponse.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .role(u.getRole())
                .status(u.getStatus())
                .avatarUrl(u.getAvatarUrl())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .build();
    }

    private AddressResponse toAddressResponse(UserAddress a, Boolean isManualAddress) {
        return AddressResponse.builder()
                .id(a.getId())
                .userId(a.getUserId())
                .recipientName(a.getRecipientName())
                .phone(a.getPhone())
                .address(a.getAddress())
                .isManualAddress(isManualAddress)
                .latitude(a.getLatitude())
                .longitude(a.getLongitude())
                .isDefault(a.getIsDefault())
                .createdAt(a.getCreatedAt())
                .build();
    }
}