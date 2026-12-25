package com.yamuna.smartAttendance.exception;

public class AlreadyMarkedException extends RuntimeException {

    public AlreadyMarkedException(Long studentId, Long sessionId) {
        super("Student " + studentId + " already marked attendance for session " + sessionId);
    }
}