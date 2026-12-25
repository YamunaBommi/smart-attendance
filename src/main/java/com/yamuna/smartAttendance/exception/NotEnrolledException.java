package com.yamuna.smartAttendance.exception;

public class NotEnrolledException extends RuntimeException {

    public NotEnrolledException(Long studentId, Long courseId) {
        super("Student " + studentId + " is not enrolled in course " + courseId);
    }
}