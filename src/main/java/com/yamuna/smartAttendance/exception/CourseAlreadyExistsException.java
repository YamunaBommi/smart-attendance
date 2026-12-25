package com.yamuna.smartAttendance.exception;

public class CourseAlreadyExistsException extends RuntimeException {

    public CourseAlreadyExistsException(String code) {
        super("Course already exists with code: " + code);
    }
}