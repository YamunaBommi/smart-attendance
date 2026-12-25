package com.yamuna.smartAttendance.exception;

public class InvalidStudentException extends RuntimeException {

    public InvalidStudentException(Long id) {
        super("User with id " + id + " is not a student");
    }
}