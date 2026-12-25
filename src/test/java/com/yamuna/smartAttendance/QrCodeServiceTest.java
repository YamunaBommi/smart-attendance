package com.yamuna.smartAttendance;

import com.yamuna.smartAttendance.config.QrCodeService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QrCodeServiceTest {

    private final QrCodeService qr =
            new QrCodeService("a-test-secret-that-is-at-least-32-characters-long");

    @Test
    void currentCodeIsAccepted() {
        String code = qr.generateCode(5L);
        assertTrue(qr.isValid(5L, code));
    }

    @Test
    void wrongCodeIsRejected() {
        assertFalse(qr.isValid(5L, "not-a-real-code"));
    }

    @Test
    void codeForAnotherSessionIsRejected() {
        String codeForSession5 = qr.generateCode(5L);
        assertFalse(qr.isValid(6L, codeForSession5));
    }

    @Test
    void nullCodeIsRejected() {
        assertFalse(qr.isValid(5L, null));
    }
}
