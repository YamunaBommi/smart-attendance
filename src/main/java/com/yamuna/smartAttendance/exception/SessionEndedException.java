package com.yamuna.smartAttendance.exception;

public class SessionEndedException extends RuntimeException {

    public SessionEndedException(Long id) {
        super("Session " + id + " has ended, attendance is closed");
    }
}