package com.rikkei.order.service;

import com.rikkei.order.entity.Order;
import com.rikkei.order.entity.Payment;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class PaymentGatewayService {

    @Value("${app.payment.vnpay.tmn-code:DEMOV210}")
    private String vnpTmnCode;

    @Value("${app.payment.vnpay.hash-secret:CHANGEME_VNPAY_SECRET}")
    private String vnpHashSecret;

    @Value("${app.payment.vnpay.pay-url:https://sandbox.vnpayment.vn/paymentv2/vpcpay.html}")
    private String vnpPayUrl;

    @Value("${app.payment.vnpay.return-url:http://localhost:8083/api/v1/payments/vnpay/return}")
    private String vnpReturnUrl;

    @Value("${app.payment.momo.partner-code:MOMO}")
    private String momoPartnerCode;

    @Value("${app.payment.momo.access-key:CHANGEME_MOMO_ACCESS_KEY}")
    private String momoAccessKey;

    @Value("${app.payment.momo.secret-key:CHANGEME_MOMO_SECRET_KEY}")
    private String momoSecretKey;

    @Value("${app.payment.momo.pay-url:https://test-payment.momo.vn/v2/gateway/api/create}")
    private String momoPayUrl;

    @Value("${app.payment.momo.ipn-url:http://localhost:8083/api/v1/payments/momo/ipn}")
    private String momoIpnUrl;

    public String createVnPayPaymentUrl(Order order, Payment payment, String clientIp) {
        long amountVnd = payment.getAmount().longValueExact() * 100L;
        String createDate = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
                .withZone(ZoneId.of("Asia/Ho_Chi_Minh"))
                .format(payment.getCreatedAt() != null ? payment.getCreatedAt() : java.time.Instant.now());

        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", vnpTmnCode);
        params.put("vnp_Amount", String.valueOf(amountVnd));
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", String.valueOf(order.getId()));
        params.put("vnp_OrderInfo", "Thanh toan don hang #" + order.getId());
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", vnpReturnUrl);
        params.put("vnp_IpAddr", StringUtils.hasText(clientIp) ? clientIp : "127.0.0.1");
        params.put("vnp_CreateDate", createDate);

        String hashData = buildQuery(params, false);
        String secureHash = hmacSha512(vnpHashSecret, hashData);
        return vnpPayUrl + "?" + buildQuery(params, true) + "&vnp_SecureHash=" + secureHash;
    }

    public boolean verifyVnPaySignature(Map<String, String> allParams) {
        String receivedHash = allParams.get("vnp_SecureHash");
        if (!StringUtils.hasText(receivedHash)) return false;

        Map<String, String> filtered = new TreeMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            String k = entry.getKey();
            if (!"vnp_SecureHash".equals(k) && !"vnp_SecureHashType".equals(k) && StringUtils.hasText(entry.getValue())) {
                filtered.put(k, entry.getValue());
            }
        }
        String computed = hmacSha512(vnpHashSecret, buildQuery(filtered, false));
        return MessageDigest.isEqual(
                computed.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
                receivedHash.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)
        );
    }

    public String createMoMoCheckoutPayload(Order order, Payment payment) {
        String requestId = "REQ-" + order.getId() + "-" + System.currentTimeMillis();
        String orderIdStr = "ORD-" + order.getId() + "-" + System.currentTimeMillis();
        String amountStr = String.valueOf(payment.getAmount().longValueExact());
        String rawSignature = "accessKey=" + momoAccessKey
                + "&amount=" + amountStr
                + "&extraData="
                + "&ipnUrl=" + momoIpnUrl
                + "&orderId=" + orderIdStr
                + "&orderInfo=Thanh toan don hang #" + order.getId()
                + "&partnerCode=" + momoPartnerCode
                + "&redirectUrl=" + vnpReturnUrl
                + "&requestId=" + requestId
                + "&requestType=captureWallet";
        String signature = hmacSha256(momoSecretKey, rawSignature);
        return momoPayUrl + "?partnerCode=" + momoPartnerCode
                + "&orderId=" + URLEncoder.encode(orderIdStr, StandardCharsets.UTF_8)
                + "&requestId=" + URLEncoder.encode(requestId, StandardCharsets.UTF_8)
                + "&signature=" + signature;
    }

    public boolean verifyMoMoSignature(String rawData, String signature) {
        if (!StringUtils.hasText(signature)) return false;
        String computed = hmacSha256(momoSecretKey, rawData);
        return MessageDigest.isEqual(
                computed.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
                signature.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)
        );
    }

    private String buildQuery(Map<String, String> params, boolean encodeValue) {
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, String> e : params.entrySet()) {
            String val = encodeValue
                    ? URLEncoder.encode(e.getValue(), StandardCharsets.US_ASCII)
                    : e.getValue();
            parts.add(e.getKey() + "=" + val);
        }
        return String.join("&", parts);
    }

    private String hmacSha512(String secret, String data) { return hmac("HmacSHA512", secret, data); }
    private String hmacSha256(String secret, String data) { return hmac("HmacSHA256", secret, data); }

    private String hmac(String algorithm, String secret, String data) {
        try {
            Mac mac = Mac.getInstance(algorithm);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), algorithm));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(raw.length * 2);
            for (byte b : raw) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot compute HMAC signature", e);
        }
    }
}