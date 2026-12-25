package com.yamuna.smartAttendance.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class QrCodeService {

    private static final long SLOT_SECONDS = 30;

    private final byte[] secret;

    public QrCodeService(@Value("${app.qr.secret}") String secret) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }

    public String generateCode(Long sessionId) {
        return buildCode(sessionId, currentSlot());
    }

    public boolean isValid(Long sessionId, String code) {
        long slot = currentSlot();
        return code != null && (code.equals(buildCode(sessionId, slot))
                || code.equals(buildCode(sessionId, slot - 1)));
    }

    public long secondsLeftInSlot() {
        return SLOT_SECONDS - (System.currentTimeMillis() / 1000) % SLOT_SECONDS;
    }

    private long currentSlot() {
        return System.currentTimeMillis() / 1000 / SLOT_SECONDS;
    }

    private String buildCode(Long sessionId, long slot) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            byte[] hash = mac.doFinal((sessionId + ":" + slot).getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash).substring(0, 16);
        } catch (Exception e) {
            throw new IllegalStateException("Could not build QR code", e);
        }
    }
}