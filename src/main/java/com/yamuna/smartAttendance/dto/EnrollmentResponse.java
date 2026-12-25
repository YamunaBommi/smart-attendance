package com.yamuna.smartAttendance.dto;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        String studentName,
        Long courseId,
        String courseName
) {}