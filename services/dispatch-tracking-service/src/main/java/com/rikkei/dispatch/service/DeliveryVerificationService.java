package com.rikkei.dispatch.service;

import com.rikkei.dispatch.entity.DeliveryVerification;
import com.rikkei.dispatch.exception.ResourceNotFoundException;
import com.rikkei.dispatch.repository.DeliveryVerificationRepository;
import com.rikkei.dispatch.util.OtpGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Service
public class DeliveryVerificationService {
    private final DeliveryVerificationRepository repo;
    private final long ttlMinutes;

    public DeliveryVerificationService(DeliveryVerificationRepository repo,
                                         @Value("${app.dispatch.otp-ttl-minutes:30}") long ttlMinutes) {
        this.repo = repo;
        this.ttlMinutes = ttlMinutes;
    }

    @Transactional
    public Map<String, Object> issueCredentials(Long orderId) {
        String otp = OtpGenerator.generateOtp6();
        String qrToken = OtpGenerator.generateQrToken(orderId);
        Instant expiresAt = Instant.now().plus(ttlMinutes, ChronoUnit.MINUTES);

        DeliveryVerification v = repo.findByOrderId(orderId).orElseGet(DeliveryVerification::new);
        v.setOrderId(orderId);
        v.setOtpHash(OtpGenerator.sha256(otp));
        v.setQrTokenHash(OtpGenerator.sha256(qrToken));
        v.setExpiresAt(expiresAt);
        v.setVerified(false);
        v.setVerifiedAt(null);
        v.setAttempts(0);
        repo.save(v);

        // Trả OTP/QR ở endpoint nội bộ/khách hàng có xác thực; không trả trong API dispatch công khai
        return Map.of("orderId", orderId, "otp", otp, "qrToken", qrToken, "expiresAt", expiresAt);
    }

    @Transactional
    public boolean verify(Long orderId, String code) {
        DeliveryVerification v = repo.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Verification not found for order " + orderId));
        if (v.isVerified()) throw new IllegalArgumentException("Verification code already used");
        if (Instant.now().isAfter(v.getExpiresAt())) throw new IllegalArgumentException("Verification code expired");

        v.setAttempts(v.getAttempts() + 1);
        String hash = OtpGenerator.sha256(code.trim());
        boolean ok = hash.equals(v.getOtpHash()) || hash.equals(v.getQrTokenHash());
        if (ok) {
            v.setVerified(true);
            v.setVerifiedAt(Instant.now());
        }
        repo.save(v);
        return ok;
    }
}