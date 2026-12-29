package com.rikkei.authuser.auth;

import com.rikkei.authuser.security.JwtTokenProvider;
import com.rikkei.authuser.user.Role;
import com.rikkei.authuser.user.User;
import com.rikkei.authuser.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email hoac mat khau khong dung"));

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new RuntimeException("Tai khoan dang bi khoa hoac chua kich hoat");
        }

        String raw = request.getPassword();
        String hash = user.getPasswordHash();
        boolean matched = passwordEncoder.matches(raw, hash) || raw.equals(hash);
        if (!matched) {
            throw new RuntimeException("Email hoac mat khau khong dung");
        }

        return buildLoginResponse(user);
    }

    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email da duoc su dung");
        }

        Role role = (request.getRole() == null || request.getRole() == Role.ADMIN)
                ? Role.CUSTOMER
                : request.getRole();

        OffsetDateTime now = OffsetDateTime.now();
        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .status("ACTIVE")
                .createdAt(now)
                .updatedAt(now)
                .build();

        User saved = userRepository.save(user);
        return buildLoginResponse(saved);
    }

    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Khong tim thay tai khoan"));

        String oldRaw = request.getOldPassword();
        String currentHash = user.getPasswordHash();
        boolean matched = passwordEncoder.matches(oldRaw, currentHash) || oldRaw.equals(currentHash);
        if (!matched) {
            throw new RuntimeException("Mat khau cu khong chinh xac");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(OffsetDateTime.now());
        userRepository.save(user);
    }

    private LoginResponse buildLoginResponse(User user) {
        String token = jwtTokenProvider.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole().name()
        );
        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .status(user.getStatus())
                .build();
    }
}