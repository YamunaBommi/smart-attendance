package com.yamuna.smartAttendance.exception;

public class NotCourseTeacherException extends RuntimeException {

    public NotCourseTeacherException(Long teacherId, Long courseId) {
        super("User " + teacherId + " is not the teacher of course " + courseId);
    }
}