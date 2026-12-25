package com.yamuna.smartAttendance.exception;

public class SessionAlreadyEndedException extends RuntimeException {

    public SessionAlreadyEndedException(Long id) {
        super("Session " + id + " has already ended");
    }
}