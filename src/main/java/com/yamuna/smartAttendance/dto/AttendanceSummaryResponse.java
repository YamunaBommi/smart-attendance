package com.yamuna.smartAttendance.dto;

public record AttendanceSummaryResponse(
        Long studentId,
        String studentName,
        Long courseId,
        String courseName,
        long classesHeld,
        long classesAttended,
        double percentage,
        boolean belowThreshold
) {}