package com.yamuna.smartAttendance.exception;

public class InvalidTeacherException extends RuntimeException {

    public InvalidTeacherException(Long id) {
        super("User with id " + id + " is not a teacher");
    }
}