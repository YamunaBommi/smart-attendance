package com.yamuna.smartAttendance.exception;

public class InvalidQrCodeException extends RuntimeException {

    public InvalidQrCodeException() {
        super("QR code is invalid or expired, scan the latest one");
    }
}